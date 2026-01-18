package pt.ipp.estg.cmu_grupo7

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import pt.ipp.estg.cmu_grupo7.core.design.theme.CMU_Grupo7Theme
import pt.ipp.estg.cmu_grupo7.data.local.ConsultasDatabase
import pt.ipp.estg.cmu_grupo7.data.repository.ConsultasRepositoryFirebase
import pt.ipp.estg.cmu_grupo7.data.sync.ConsultasForegroundService
import pt.ipp.estg.cmu_grupo7.user_interface.navigation.AppNavHost
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModel
import pt.ipp.estg.cmu_grupo7.user_interface.state.AuthViewModelFactory
import pt.ipp.estg.cmu_grupo7.user_interface.state.ConsultasViewModel
import pt.ipp.estg.cmu_grupo7.user_interface.state.ConsultasViewModelFactory

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //val serviceIntent = Intent(this, ConsultasForegroundService::class.java)
        //startForegroundService(serviceIntent)

        FirebaseApp.initializeApp(this)

        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }

            CMU_Grupo7Theme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val context = LocalContext.current

                val database = ConsultasDatabase.getInstance(context)
                val dao = database.consultasDao()

                val firestore = FirebaseFirestore.getInstance()
                val auth = FirebaseAuth.getInstance()

                val consultasRepository = ConsultasRepositoryFirebase(
                    dao = dao,
                    firestore = firestore,
                    auth = auth
                )

                val consultasViewModel: ConsultasViewModel = viewModel(
                    factory = ConsultasViewModelFactory(consultasRepository)
                )

                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(auth)
                )

                AppNavHost(
                    navController = navController,
                    consultasViewModel = consultasViewModel,
                    authViewModel = authViewModel,
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { isDarkTheme = it }
                )
            }
        }
    }
}
