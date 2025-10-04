package com.sliit.wellness

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.sliit.wellness.databinding.ActivityMainBinding
import com.sliit.wellness.reminder.ReminderScheduler
import com.sliit.wellness.utils.CrashLogger
import com.sliit.wellness.utils.StartupSeeder

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        installCrashHandler()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.topAppBar)

        ensureNavHost()
        StartupSeeder.seedIfEmpty(this)
        requestNotificationPermissionIfNeeded()
        scheduleBackgroundWorkers()
    }

    private fun installCrashHandler() {
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            CrashLogger.logException(this, e)
            Log.e("MainActivity", "FATAL in thread ${t.name}", e)
        }
    }

    private fun ensureNavHost() {
        var navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as? NavHostFragment
        if (navHost == null) {
            val created = NavHostFragment.create(R.navigation.nav_graph)
            supportFragmentManager.beginTransaction()
                .replace(R.id.nav_host, created)
                .setPrimaryNavigationFragment(created)
                .commitNowAllowingStateLoss()
            navHost = created
        }
        val navController = navHost.navController
        appBarConfiguration = AppBarConfiguration(
            setOf(R.id.habitsFragment, R.id.moodFragment, R.id.moodTrendFragment, R.id.hydrationFragment, R.id.settingsFragment)
        )
        try {
            setupActionBarWithNavController(navController, appBarConfiguration)
            binding.bottomNav.setupWithNavController(navController)
            navController.addOnDestinationChangedListener { _, destination, _ ->
                Log.d("NavDebug", "Navigated to ${destination.label} (id=${destination.id})")
                binding.topAppBar.title = destination.label ?: getString(R.string.app_name)
            }
        } catch (e: Exception) {
            CrashLogger.logException(this, e)
            Log.e("MainActivity", "Nav setup failed", e)
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }

    private fun scheduleBackgroundWorkers() {
        try {
            ReminderScheduler.scheduleHydration(this)
        } catch (e: Exception) {
            CrashLogger.logException(this, e)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as? NavHostFragment
        val navController = navHost?.navController
        return navController?.navigateUp(appBarConfiguration) ?: super.onSupportNavigateUp()
    }
}
