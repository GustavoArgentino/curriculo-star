package br.com.curriculostar.app.data.resume

import br.com.curriculostar.app.data.resume.dto.ResumeDetail
import br.com.curriculostar.app.data.resume.dto.ResumeRequest
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ResumeApi {
	@GET("resumes")
	suspend fun list(): List<ResumeSummary>

	@GET("resumes/{id}")
	suspend fun search(@Path("id") id: String): ResumeDetail

	@POST("resumes")
	suspend fun create(@Body request: ResumeRequest): ResumeDetail

	@PUT("resumes/{id}")
	suspend fun update(@Path("id") id: String, @Body request: ResumeRequest): ResumeDetail

	@POST("resumes/{id}/duplicate")
	suspend fun duplicate(@Path("id") id: String): ResumeDetail

	@DELETE("resumes/{id}")
	suspend fun delete(@Path("id") id: String)
}
