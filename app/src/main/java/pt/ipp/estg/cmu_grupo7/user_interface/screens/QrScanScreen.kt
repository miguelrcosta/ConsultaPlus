package pt.ipp.estg.cmu_grupo7.ui.screens

import android.hardware.Camera
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import pt.ipp.estg.cmu_grupo7.user_interface.navigation.Screen

@Composable
fun QrScanScreen(
    navController: NavHostController
) {
    val context = LocalContext.current

    val barcodeLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            val qrText = result.contents

            navController.navigate(Screen.BookAppointment.route)

            Toast.makeText(context, "QR lido: $qrText", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Leitura cancelada", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Ler código QR para marcar consulta")
            Spacer(Modifier.height(16.dp))

            Button(onClick = {
                val options = ScanOptions().apply {
                    setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    setPrompt("Aponte a câmara para o código QR")
                    setBeepEnabled(false)
                    setOrientationLocked(true)

                   val backId = backCameraIdOrMinus1()
                    val frontId = frontCameraIdOrMinus1()
                    val chosenId = when {
                        backId >= 0 -> backId
                        frontId >= 0 -> frontId
                        else -> 0
                    }
                    setCameraId(chosenId)
                }

                barcodeLauncher.launch(options)
            }) {
                Text("Ler QR")
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun backCameraIdOrMinus1(): Int {
    val info = Camera.CameraInfo()
    for (i in 0 until Camera.getNumberOfCameras()) {
        Camera.getCameraInfo(i, info)
        if (info.facing == Camera.CameraInfo.CAMERA_FACING_BACK) return i
    }
    return -1
}

@Suppress("DEPRECATION")
private fun frontCameraIdOrMinus1(): Int {
    val info = Camera.CameraInfo()
    for (i in 0 until Camera.getNumberOfCameras()) {
        Camera.getCameraInfo(i, info)
        if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) return i
    }
    return -1
}
