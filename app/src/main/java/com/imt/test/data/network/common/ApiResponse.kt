package com.imt.test.data.network.common

import retrofit2.Response

/**
 * Common class used by API responses.
 * @param <T> the type of the response object
</T> */
@Suppress("unused") // T is used in extending classes
sealed class ApiResponse<T> {
    companion object {
        fun <T> create(error: Throwable): ApiErrorResponse<T> {
//            return ApiErrorResponse(error.message ?: "unknown error")
            return ApiErrorResponse("Communication failed. Please try again in a location with good signal reception.")
        }

        fun <T> create(response: Response<T>): ApiResponse<T> {
            return if (response.isSuccessful) {
                val body = response.body()
                if (body == null || response.code() == 204) {
                    ApiEmptyResponse()
                } else {
                    ApiSuccessResponse(
                        body = body
                    )
                }
            } else {
//                val msg = response.errorBody()?.string()
//                val errorMsg = if (msg.isNullOrEmpty()) {
//                    response.message()
//                } else {
//                    msg
//                }
                val errorMsg = when (response.code()) {
                    400 -> "Invalid request parameters specified"
                    401 -> "API access token is invalid or unauthorized"
                    404 -> "Accessing non-existent URL"
                    429 -> "Request limit exceeded"
                    500 -> "Unknown error"
                    405 -> "A problem has occurred. Please try again."
                    else -> response.errorBody()?.string()
                }
                ApiErrorResponse("$errorMsg")
            }
        }
    }
}

/**
 * separate class for HTTP 204 resposes so that we can make ApiSuccessResponse's body non-null.
 */
class ApiEmptyResponse<T> : ApiResponse<T>()

data class ApiSuccessResponse<T>(val body: T) : ApiResponse<T>()

data class ApiErrorResponse<T>(val errorMessage: String) : ApiResponse<T>()