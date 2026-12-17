
package com.socialtub.auth

import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.healthRoutes() {
    get("/health") {
        call.respond(
            mapOf(
                "status" to "ok",
                "service" to "socialtub-ktor-auth",
                "message" to "Ktor backend is running"
            )
        )
    }
}
