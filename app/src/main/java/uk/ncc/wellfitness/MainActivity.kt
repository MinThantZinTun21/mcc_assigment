package uk.ncc.wellfitness

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import dagger.hilt.android.AndroidEntryPoint
import uk.ncc.wellfitness.data.session.SessionManager
import uk.ncc.wellfitness.databinding.ActivityMainBinding
import javax.inject.Inject
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var sessionManager: SessionManager

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigation.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val showMainChrome = destination.id != R.id.loginFragment &&
                destination.id != R.id.registerFragment &&
                destination.id != R.id.trackingSetupFragment &&
                destination.id != R.id.liveTrackingFragment
            binding.bottomNavigation.isVisible = showMainChrome
            binding.bottomNavDivider.isVisible = showMainChrome
            binding.toolbar.isVisible = showMainChrome
            binding.toolbarDivider.isVisible = showMainChrome
            if (showMainChrome) {
                binding.toolbar.title = destination.label ?: getString(R.string.app_name)
            }
        }

        if (savedInstanceState == null &&
            sessionManager.currentUser.value != null &&
            navController.currentDestination?.id == R.id.loginFragment
        ) {
            navController.navigate(
                R.id.action_loginFragment_to_homeFragment,
                null,
                NavOptions.Builder()
                    .setPopUpTo(R.id.loginFragment, true)
                    .build()
            )
        }
    }
}