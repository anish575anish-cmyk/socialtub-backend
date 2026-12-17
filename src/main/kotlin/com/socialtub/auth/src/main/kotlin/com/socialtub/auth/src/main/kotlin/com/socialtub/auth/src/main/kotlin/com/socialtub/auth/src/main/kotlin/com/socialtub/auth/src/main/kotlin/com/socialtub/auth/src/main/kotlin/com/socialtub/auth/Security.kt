
package com.socialtub.auth

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*

fun Application.configureSecurity() {
    install(Authentication) {
        // JWT authentication will be configured
        // after JwtService.kt is connected.
    }
}
