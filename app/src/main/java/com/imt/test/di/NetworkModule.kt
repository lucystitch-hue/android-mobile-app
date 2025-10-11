package com.imt.test.di

import android.content.Context
import com.imt.test.BuildConfig
import com.imt.test.common.util.Utils.ignoreAllSSLErrors
import com.imt.test.data.database.dao.*
import com.imt.test.data.network.AppService
import com.imt.test.data.network.repository.*
import com.imt.test.data.network.util.LiveDataCallAdapterFactory
import com.imt.test.domain.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import org.mozilla.geckoview.GeckoRuntime
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Singleton // Provide always the same instance
    @Provides
    fun providesCoroutineScope(): CoroutineScope {
        // Run this code when providing an instance of CoroutineScope
        return CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }

    @Singleton
    @Provides
    fun provideOkHttpClient() = if (BuildConfig.DEBUG) {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        OkHttpClient.Builder()
            .ignoreAllSSLErrors()
            .addInterceptor(Interceptor { chain ->
                val newRequest: Request = chain.request().newBuilder()
                    .addHeader("Accept-Language", "ja")
                    .build()
                chain.proceed(newRequest)
            })
            .addInterceptor(loggingInterceptor)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .hostnameVerifier(hostnameVerifier = { _, _ -> true })
            .build()
    } else {
        OkHttpClient
            .Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .ignoreAllSSLErrors()
            .hostnameVerifier(hostnameVerifier = { _, _ -> true })
            .build()
    }

    @Singleton
    @Provides
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .addCallAdapterFactory(LiveDataCallAdapterFactory())
        .baseUrl(BuildConfig.SERVER_URL)
        .client(okHttpClient)
        .build()

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): AppService =
        retrofit.create(AppService::class.java)

    @Provides
    @Singleton
    fun provideDummyRepository(
        @ApplicationContext context: Context,
        externalScope: CoroutineScope,
        dummyDao: DummyDao,
        dummyAppService: AppService
    ): BaseDummyRepository =
        DummyRepository(context, externalScope, dummyDao, dummyAppService)

    @Provides
    @Singleton
    fun providesCurrentRaceRepository(
        @ApplicationContext context: Context,
        externalScope: CoroutineScope,
        currentRaceDao: CurrentRaceDao,
        currentRaceAppService: AppService
    ): BaseCurrentRaceRepository = CurrentRaceRepository(context, externalScope, currentRaceDao, currentRaceAppService)

    @Provides
    @Singleton
    fun provideNewsXmlParser() = NewsXmlParser()

    @Provides
    @Singleton
    fun provideNewsRepository(
        newsXmlParser: NewsXmlParser,
        externalScope: CoroutineScope
    ): BaseNewsRepository = NewsRepository(externalScope, newsXmlParser)

    @Provides
    @Singleton
    fun provideTopicRepository(
        @ApplicationContext context: Context,
        externalScope: CoroutineScope,
        topicDao: TopicDao,
        topicAppService: AppService
    ): BaseTopicRepository =
        TopicRepository(context, externalScope, topicDao, topicAppService)

    @Provides
    @Singleton
    fun provideUserInfoRepository(
        @ApplicationContext context: Context,
        externalScope: CoroutineScope,
        userInfoDao: UserInfoDao,
        userAppService: AppService
    ): BaseUserInfoRepository =
        UserInfoRepository(context, externalScope, userInfoDao, userAppService)

    @Provides
    @Singleton
    fun providePreviewBakenImageRepository(
        @ApplicationContext context: Context,
        userAppService: AppService
    ): BaseBakenImageRepository =
        BakenImageRepository(context, userAppService)

    @Provides
    @Singleton
    fun provideBettingTicketRepository(
        @ApplicationContext context: Context,
        externalScope: CoroutineScope,
        bettingTicketDao: BettingTicketDao,
        userAppService: AppService
    ): BaseBettingTicketRepository =
        BettingTicketRepository(context, externalScope, bettingTicketDao, userAppService)

    @Provides
    @Singleton
    fun provideFcmRepository(
        @ApplicationContext context: Context,
        appService: AppService
    ): BaseFcmRepository =
        FcmRepository(context, appService)

    @Provides
    @Singleton
    fun provideAuthenticationRepository(
        @ApplicationContext context: Context,
        appService: AppService
    ): BaseAuthenticationRepository = AuthenticationRepository(context, appService)

    @Provides
    @Singleton
    fun provideIpatRepository(
        @ApplicationContext context: Context,
        appService: AppService
    ): BaseIpatRepository = IpatRepository(context, appService)

    @Provides
    @Singleton
    fun provideNotificationRepository(
        @ApplicationContext context: Context,
        appService: AppService
    ): BaseNotificationRepository = NotificationRepository(context, appService)

    @Provides
    @Singleton
    fun provideUrgentNoticeRepository(
        @ApplicationContext context: Context,
        appService: AppService
    ): BaseUrgentNotice = UrgentNoticeRepository(context, appService)

    @Provides
    @Singleton
    @Named("postalCode")
    fun provideRetrofitPostalCode(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(LiveDataCallAdapterFactory())
            .baseUrl(BuildConfig.SERVER_POSTAL_CODE)
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    @Named("postalCode")
    fun provideApiServicePostalCode(@Named("postalCode") retrofit: Retrofit): AppService =
        retrofit.create(AppService::class.java)

    @Provides
    @Singleton
    fun providePostalCodeRepository(
        @Named("postalCode") appService: AppService
    ): BasePostalCodeRepository = PostalCodeRepository(appService)

    @Provides
    @Singleton
    fun provideGeckoViewRunTime(@ApplicationContext context: Context): GeckoRuntime {
        return GeckoRuntime.create(context)
    }

    @Provides
    @Singleton
    fun provideNotificationRepo(@ApplicationContext context: Context, appService: AppService) =
        NotificationRepository(context, appService)

    @Provides
    @Singleton
    fun provideUmacaRepository(umacaDao: UmacaDao): BaseUmacaRepository = UmacaRepository(umacaDao)

    @Provides
    @Singleton
    fun provideFavouriteRepository(appService: AppService): BaseFavouriteRepository = FavouriteRepository(appService)
}