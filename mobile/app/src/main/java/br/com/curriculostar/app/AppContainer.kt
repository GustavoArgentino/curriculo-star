package br.com.curriculostar.app

import android.content.Context
import br.com.curriculostar.app.data.analysis.AnalysisApi
import br.com.curriculostar.app.data.analysis.AnalysisRepository
import br.com.curriculostar.app.data.analysis.RemoteAnalysisRepository
import br.com.curriculostar.app.data.auth.AuthApi
import br.com.curriculostar.app.data.auth.AuthRepository
import br.com.curriculostar.app.data.auth.GoogleSignIn
import br.com.curriculostar.app.data.auth.GoogleSignInClient
import br.com.curriculostar.app.data.auth.RemoteAuthRepository
import br.com.curriculostar.app.data.experience.ExperienceApi
import br.com.curriculostar.app.data.experience.ExperienceRepository
import br.com.curriculostar.app.data.experience.RemoteExperienceRepository
import br.com.curriculostar.app.data.job.JobApi
import br.com.curriculostar.app.data.job.JobRepository
import br.com.curriculostar.app.data.job.RemoteJobRepository
import br.com.curriculostar.app.data.pdf.PdfApi
import br.com.curriculostar.app.data.pdf.PdfRepository
import br.com.curriculostar.app.data.pdf.RemotePdfRepository
import br.com.curriculostar.app.data.preferences.DataStorePreferencesStore
import br.com.curriculostar.app.data.preferences.PreferencesStore
import br.com.curriculostar.app.data.profile.ProfileApi
import br.com.curriculostar.app.data.profile.ProfileRepository
import br.com.curriculostar.app.data.profile.RemoteProfileRepository
import br.com.curriculostar.app.data.resume.RemoteResumeRepository
import br.com.curriculostar.app.data.resume.ResumeApi
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.session.AuthInterceptor
import br.com.curriculostar.app.data.session.DataStoreSessionStore
import br.com.curriculostar.app.data.session.SessionStore
import br.com.curriculostar.app.data.status.RemoteStatusRepository
import br.com.curriculostar.app.data.status.StatusApi
import br.com.curriculostar.app.data.status.StatusRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AppContainer(context: Context, serverUrl: String = BuildConfig.SERVER_URL) {

	val googleSignIn: GoogleSignIn = GoogleSignInClient(BuildConfig.GOOGLE_WEB_CLIENT_ID)

	private val scope = CoroutineScope(SupervisorJob())

	private val json = Json { ignoreUnknownKeys = true }

	val sessionStore: SessionStore = DataStoreSessionStore(context.applicationContext, scope)

	private val okHttp = OkHttpClient.Builder()
		.connectTimeout(10, TimeUnit.SECONDS)
		.readTimeout(30, TimeUnit.SECONDS)
		.addInterceptor(AuthInterceptor(sessionStore))
		.build()

	private val retrofit = Retrofit.Builder()
		.baseUrl(serverUrl)
		.client(okHttp)
		.addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
		.build()

	val statusRepository: StatusRepository =
		RemoteStatusRepository(retrofit.create(StatusApi::class.java), json)

	val authRepository: AuthRepository =
		RemoteAuthRepository(retrofit.create(AuthApi::class.java), sessionStore, json)

	val profileRepository: ProfileRepository =
		RemoteProfileRepository(retrofit.create(ProfileApi::class.java), json)

	val resumeRepository: ResumeRepository =
		RemoteResumeRepository(retrofit.create(ResumeApi::class.java), json)

	val experienceRepository: ExperienceRepository =
		RemoteExperienceRepository(retrofit.create(ExperienceApi::class.java), json)

	val analysisRepository: AnalysisRepository =
		RemoteAnalysisRepository(retrofit.create(AnalysisApi::class.java), json)

	val pdfRepository: PdfRepository = RemotePdfRepository(retrofit.create(PdfApi::class.java), json)

	val jobRepository: JobRepository = RemoteJobRepository(retrofit.create(JobApi::class.java), json)

	val preferencesStore: PreferencesStore = DataStorePreferencesStore(context.applicationContext)
}
