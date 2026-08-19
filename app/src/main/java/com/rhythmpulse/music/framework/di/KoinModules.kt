package com.rhythmpulse.music.framework.di

import com.rhythmpulse.music.data.local.MusicLocalDataSource
import com.rhythmpulse.music.data.remote.ApiConfig
import com.rhythmpulse.music.data.remote.MusicRemoteDataSource
import com.rhythmpulse.music.data.remote.api.ItunesApi
import com.rhythmpulse.music.data.remote.api.MusicApi
import com.rhythmpulse.music.data.repository.MusicRepositoryImpl
import com.rhythmpulse.music.data.repository.PlayerRepositoryImpl
import com.rhythmpulse.music.domain.repository.MusicRepository
import com.rhythmpulse.music.domain.repository.PlayerRepository
import com.rhythmpulse.music.domain.usecase.ControlPlaybackUseCase
import com.rhythmpulse.music.domain.usecase.GetHomeDataUseCase
import com.rhythmpulse.music.domain.usecase.GetPlaylistDetailUseCase
import com.rhythmpulse.music.domain.usecase.ObservePlayerStateUseCase
import com.rhythmpulse.music.domain.usecase.PlayPlaylistUseCase
import com.rhythmpulse.music.domain.usecase.PlayTrackUseCase
import com.rhythmpulse.music.domain.usecase.SearchTracksUseCase
import com.rhythmpulse.music.framework.player.ExoPlayerManager
import com.rhythmpulse.music.ui.viewmodel.HomeViewModel
import com.rhythmpulse.music.ui.viewmodel.PlaylistViewModel
import com.rhythmpulse.music.ui.viewmodel.PlayerViewModel
import com.rhythmpulse.music.ui.viewmodel.QueueViewModel
import com.rhythmpulse.music.ui.viewmodel.SearchViewModel
import com.rhythmpulse.music.ui.viewmodel.SettingsViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val JAMENDO_BASE_URL = "https://api.jamendo.com/v3.0/"
private const val ITUNES_BASE_URL = "https://itunes.apple.com/"

val networkModule = module {
    single {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(JAMENDO_BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single {
        get<Retrofit>().create(MusicApi::class.java)
    }

    single {
        Retrofit.Builder()
            .baseUrl(ITUNES_BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ItunesApi::class.java)
    }
}

val dataModule = module {
    single { ApiConfig(androidContext()) }
    single { MusicRemoteDataSource(get(), get(), get()) }
    single { MusicLocalDataSource(androidContext()) }
    single { ExoPlayerManager(androidContext()) }
    single<MusicRepository> { MusicRepositoryImpl(get(), get()) }
    single<PlayerRepository> { PlayerRepositoryImpl(get()) }
}

val domainModule = module {
    factory { GetHomeDataUseCase(get()) }
    factory { GetPlaylistDetailUseCase(get()) }
    factory { PlayTrackUseCase(get()) }
    factory { PlayPlaylistUseCase(get()) }
    factory { ControlPlaybackUseCase(get()) }
    factory { ObservePlayerStateUseCase(get()) }
    factory { SearchTracksUseCase(get()) }
}

val viewModelModule = module {
    viewModel { HomeViewModel(get()) }
    viewModel { PlaylistViewModel(get(), get()) }
    viewModel { PlayerViewModel(get(), get(), get()) }
    viewModel { QueueViewModel(get()) }
    viewModel { SearchViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
}

val appModules = listOf(
    networkModule,
    dataModule,
    domainModule,
    viewModelModule
)