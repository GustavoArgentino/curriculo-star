package br.com.curriculostar.app.data

class NetworkError(val reason: ErrorReason, cause: Throwable? = null) : Exception(reason.toString(), cause)
