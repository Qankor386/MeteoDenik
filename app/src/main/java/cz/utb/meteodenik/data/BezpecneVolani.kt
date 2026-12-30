package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.format.DateTimeParseException
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "Sit"

internal suspend fun <T> bezpecneVolani(
    blok: suspend () -> T
): VysledekSite<T> =
    try {
        VysledekSite.Uspech(blok())
    } catch (e: CancellationException) {
        throw e
    } catch (e: UnknownHostException) {
        Log.e(TAG, "BEZ_PRIPOJENI: server nelze najít", e)
        VysledekSite.Selhani(DuvodSelhani.BEZ_PRIPOJENI)
    } catch (e: SocketTimeoutException) {
        Log.e(TAG, "SERVER_NEODPOVIDA: vypršel časový limit", e)
        VysledekSite.Selhani(DuvodSelhani.SERVER_NEODPOVIDA)
    } catch (e: HttpException) {
        Log.e(TAG, "HTTP chyba: ${e.code()}", e)

        VysledekSite.Selhani(
            when {
                e.code() == 429 ->
                    DuvodSelhani.PRILIS_MNOHO_DOTAZU

                e.code() in 400..499 ->
                    DuvodSelhani.CHYBA_POZADAVKU

                else ->
                    DuvodSelhani.CHYBA_SERVERU
            }
        )
    } catch (e: SerializationException) {
        Log.e(TAG, "NEPLATNA_ODPOVED: chyba JSON", e)
        VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
    } catch (e: DateTimeParseException) {
        Log.e(TAG, "NEPLATNA_ODPOVED: chyba formátu času", e)
        VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
    } catch (e: IOException) {
        Log.e(TAG, "JINA_CHYBA_SITE", e)
        VysledekSite.Selhani(DuvodSelhani.JINA_CHYBA_SITE)
    }
