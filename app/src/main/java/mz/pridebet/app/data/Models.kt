package mz.pridebet.app.data

data class LoginRequest(
    val password: String,
    val phone: String
)

data class LoginResponse(
    val statusCode: Int? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val user: UserDto? = null,
    val errMsg: String? = null,
    val msg: String? = null
)

data class UserResponse(
    val user: UserDto? = null,
    val errMsg: String? = null
)

data class UserDto(
    val id: Long? = null,
    val userName: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val birthDate: String? = null,
    val phone: String? = null,
    val balance: Double? = null,
    val operatorID: Int? = null,
    val network: Int? = null,
    val showBalance: Boolean? = null,
    val operatorIDs: List<Int>? = null,
    val hasCashback: Boolean? = null,
    val cashbackAmount: Double? = null,
    val registrationDate: String? = null,
    val hasCommission: Boolean? = null,
    val lastDeposit: Double? = null
)

data class Session(
    val accessToken: String,
    val refreshToken: String = "",
    val phone: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val balance: Double = 0.0
) {
    val displayName: String
        get() = listOf(firstName, lastName)
            .joinToString(" ") { it.trim() }
            .trim()
            .ifBlank { phone.ifBlank { "Jogador" } }
}
