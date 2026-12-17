package com.socialtub.auth

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.http.*
import kotlinx.serialization.json.Json

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080

    val clientIds = System.getenv("GOOGLE_WEB_CLIENT_ID")
        ?.split(",")
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?.toSet()
        ?: emptySet()

    embeddedServer(
        Netty,
        host = "0.0.0.0",
        port = port
    ) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                ignoreUnknownKeys = true
            })
        }

        install(StatusPages) {
            exception<Throwable> { call, cause ->
                environment.log.error("Server error", cause)
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Internal server error")
                )
            }
        }

        val verifier = GoogleJwksIdTokenVerifier(clientIds)

        routing {
            get("/") {
                call.respondText("SocialTub Ktor Backend is running")
            }

            get("/health") {
                call.respond(
                    mapOf(
                        "status" to "ok",
                        "service" to "socialtub-ktor-auth"
                    )
                )
            }

            authRoutes(verifier)
        }
    }.start(wait = true)
}
