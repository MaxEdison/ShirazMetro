package com.alirahimi.shirazmetro.core.presentation

import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.resources.Res
import com.alirahimi.shirazmetro.resources.error_disk_full
import com.alirahimi.shirazmetro.resources.error_no_internet
import com.alirahimi.shirazmetro.resources.error_not_found
import com.alirahimi.shirazmetro.resources.error_request_timeout
import com.alirahimi.shirazmetro.resources.error_serialization
import com.alirahimi.shirazmetro.resources.error_server
import com.alirahimi.shirazmetro.resources.error_too_many_requests
import com.alirahimi.shirazmetro.resources.error_unknown

fun DataError.toUiText(): UiText {
    val resource = when (this) {
        DataError.Network.NO_INTERNET -> Res.string.error_no_internet
        DataError.Network.REQUEST_TIMEOUT -> Res.string.error_request_timeout
        DataError.Network.TOO_MANY_REQUESTS -> Res.string.error_too_many_requests
        DataError.Network.SERVER_ERROR,
        DataError.Network.SERVICE_UNAVAILABLE,
            -> Res.string.error_server

        DataError.Network.SERIALIZATION -> Res.string.error_serialization
        DataError.Network.NOT_FOUND,
        DataError.Local.NOT_FOUND,
            -> Res.string.error_not_found

        DataError.Local.DISK_FULL -> Res.string.error_disk_full
        DataError.Network.BAD_REQUEST,
        DataError.Network.UNAUTHORIZED,
        DataError.Network.FORBIDDEN,
        DataError.Network.CONFLICT,
        DataError.Network.PAYLOAD_TOO_LARGE,
        DataError.Network.UNKNOWN,
        DataError.Local.UNKNOWN,
            -> Res.string.error_unknown
    }
    return UiText.StringResourceId(resource)
}
