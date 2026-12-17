package com.socialtub.auth

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class GoogleAuthRequest(
    val idToken: String,
    val platform: String,
    val packageName: String? = null,
    val bundleId: String? = null
)

@Serializable
data class GoogleAuthResponse(
    val verified: Boolean,
    val email: String,
    val googleSub: String,
    val name: String?,
    val picture: String?,
    val platform: String
)

@Serializable
data class AuthErrorResponse(
    val error: String
)

fun Route.authRoutes(
    verifier: GoogleJwksIdTokenVerifier
) {
    post("/api/v1/auth/google/android") {
        handleGoogleAuth(verifier, "android")
    }

    post("/api/v1/auth/google/ios") {
        handleGoogleAuth(verifier, "ios")
    }
}

private suspend fun ApplicationCall.handleGoogleAuth(
    verifier: GoogleJwksIdTokenVerifier,
    expectedPlatform: String
) {
    try {
        val request = receive<GoogleAuthRequest>()

        if (request.platform != expectedPlatform) {
            respond(
                HttpStatusCode.BadRequest,
                AuthErrorResponse("Invalid platform")
            )
            return
        }

        if (expectedPlatform == "android" &&
            request.packageName != null &&
            request.packageName != "Com.SocialTub.app"
        ) {
            respond(
                HttpStatusCode.BadRequest,
                AuthErrorResponse("Invalid Android package")
            )
            return
        }

        if (expectedPlatform == "ios" &&
            request.bundleId != null &&
            request.bundleId != "Com.SocialTub.app"
        ) {
            respond(
                HttpStatusCode.BadRequest,
                AuthErrorResponse("Invalid iOS bundle")
            )
            return
        }

        val identity = verifier.verify(request.idToken)

        respond(
            HttpStatusCode.OK,
            GoogleAuthResponse(
                verified = true,
                email = identity.email,
                googleSub = identity.googleSub,
                name = identity.name,
                picture = identity.picture,
                platform = expectedPlatform
            )
        )
    } catch (e: TokenVerificationException) {
        respond(
            HttpStatusCode.Unauthorized,
            AuthErrorResponse("Google token verification failed")
        )
    } catch (e: Exception) {
        respond(
            HttpStatusCode.BadRequest,
            AuthErrorResponse("Invalid authentication request")
        )
    }
}
