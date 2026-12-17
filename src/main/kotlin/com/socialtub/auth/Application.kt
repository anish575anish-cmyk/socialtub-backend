package com.socialtub.auth

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080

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
        }
    }.start(wait = true)
}
