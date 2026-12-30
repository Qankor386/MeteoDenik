package cz.utb.meteodenik

import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import cz.utb.meteodenik.ui.MestaObrazovka

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.ui.VizitkaKarta

private const val TAG = "Cyklus"

class MainActivity : ComponentActivity() {

    private val receiver = ZaznamUlozenReceiver { mesto ->
        Log.d(TAG, "MainActivity dostala zprávu o uložení: $mesto")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(
            TAG,
            "MainActivity.onCreate (savedInstanceState == null: ${savedInstanceState == null})"
        )

        enableEdgeToEdge()

        setContent {
            MeteoDenikTheme {
//                MestaObrazovka()
                VizitkaKarta(
                    jmeno = "Martin Berčík",
                    obor = "Informační technologie · 3. ročník",
                    email = "martin@example.com",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "MainActivity.onStart")

        ContextCompat.registerReceiver(
            this,
            receiver,
            IntentFilter(ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "MainActivity.onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "MainActivity.onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "MainActivity.onStop")

        unregisterReceiver(receiver)
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "MainActivity.onRestart")
    }

    override fun onDestroy() {
        Log.d(
            TAG,
            "MainActivity.onDestroy (isFinishing=$isFinishing, isChangingConfigurations=$isChangingConfigurations)"
        )

        super.onDestroy()
    }
}
