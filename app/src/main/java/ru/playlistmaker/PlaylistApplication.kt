package ru.playlistmaker

import android.app.Application
import org.koin.core.context.startKoin
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.playlistmaker.data.NetworkClient
import ru.playlistmaker.data.TracksRepositoryImpl
import ru.playlistmaker.domain.TracksRepository
import ru.playlistmaker.ui.SearchViewModel
import ru.playlistmaker.library.LibraryDatabase
import ru.playlistmaker.library.LibraryViewModel
import ru.playlistmaker.library.SearchHistory

class PlaylistApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(module {
                single<NetworkClient> {
                    Retrofit.Builder().baseUrl("https://itunes.apple.com/")
                        .addConverterFactory(GsonConverterFactory.create()).build().create(NetworkClient::class.java)
                }
                single<TracksRepository> { TracksRepositoryImpl(get()) }
                single { LibraryDatabase(this@PlaylistApplication) }
                single { SearchHistory(this@PlaylistApplication) }
                factory { SearchViewModel(get()) }
                factory { LibraryViewModel(get(), get()) }
            })
        }
    }
}
