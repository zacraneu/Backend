package com.app.docservice.common.exception

class ValidationException(message: String) : RuntimeException(message)
class AuthException(message: String) : RuntimeException(message)
class NotFoundException(message: String) : RuntimeException(message)
class ForbiddenException(message: String) : RuntimeException(message)
