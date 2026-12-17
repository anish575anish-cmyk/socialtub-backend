package com.socialtub.auth

import com.auth0.jwk.JwkProviderBuilder
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.net.URL
import java.security.interfaces.RSAPublicKey
import java.util.concurrent.TimeUnit

data class VerifiedGoogleIdentity(
    val googleSub: String,
    val email: String,
    val name: String?,
    val picture: String?
)

class TokenVerificationException(message: String) :
    RuntimeException(message)

class GoogleJwksIdTokenVerifier(
    private val expectedClientIds: Set<String>
) {
    private val jwkProvider = JwkProviderBuilder(
        URL("https://www.googleapis.com/oauth2/v3/certs")
    )
        .cached(10, 24, TimeUnit.HOURS)
        .rateLimited(10, 1, TimeUnit.MINUTES)
        .build()

    fun verify(idToken: String): VerifiedGoogleIdentity {
        try {
            require(idToken.isNotBlank()) {
                "ID token is missing"
            }

            val unverified = JWT.decode(idToken)

            require(unverified.algorithm == "RS256") {
                "Unsupported token algorithm"
            }

            val jwk = jwkProvider.get(unverified.keyId)
            val publicKey = jwk.publicKey as? RSAPublicKey
                ?: throw TokenVerificationException("Invalid signing key")

            val algorithm = Algorithm.RSA256(publicKey, null)

            val verifier = JWT.require(algorithm)
                .withIssuer(
                    "https://accounts.google.com",
                    "accounts.google.com"
                )
                .build()

            val decoded = verifier.verify(idToken)

            if (decoded.audience.none { it in expectedClientIds }) {
                throw TokenVerificationException("Invalid token audience")
            }

            val subject = decoded.subject
                ?: throw TokenVerificationException("Missing Google subject")

            val email = decoded.getClaim("email").asString()
                ?: throw TokenVerificationException("Missing email")

            if (!decoded.getClaim("email_verified").asBoolean()) {
                throw TokenVerificationException("Email is not verified")
            }

            return VerifiedGoogleIdentity(
                googleSub = subject,
                email = email,
                name = decoded.getClaim("name").asString(),
                picture = decoded.getClaim("picture").asString()
            )
        } catch (e: TokenVerificationException) {
            throw e
        } catch (e: Exception) {
            throw TokenVerificationException("Google ID token verification failed")
        }
    }
}
