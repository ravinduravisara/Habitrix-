package com.sliit.wellness.ui.settings

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.sliit.wellness.data.prefs.PrefKeys
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.databinding.FragmentSettingsBinding
import com.sliit.wellness.reminder.ReminderScheduler

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefStore: PrefStore

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        prefStore = PrefStore(requireContext())
        // Hydration switch initial state
        val enabled = prefStore.getBoolean(PrefKeys.HYDRATION_ENABLED, false)
        binding.switchHydration.isChecked = enabled
        applyHydrationState(enabled, schedule = false)

        binding.switchHydration.setOnCheckedChangeListener { _, isOn ->
            prefStore.putBoolean(PrefKeys.HYDRATION_ENABLED, isOn)
            applyHydrationState(isOn, schedule = true)
        }

        // About text (app name and version)
        val pm = requireContext().packageManager
        val pkg = requireContext().packageName
        val info = pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
        val versionName = info.versionName ?: "1.0"
        binding.txtAboutSub.text = getString(com.sliit.wellness.R.string.settings_about_sub, getString(com.sliit.wellness.R.string.app_name), versionName)

        binding.rowAbout.setOnClickListener {
            // Simple about dialog
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(getString(com.sliit.wellness.R.string.settings_about_title))
                .setMessage("${getString(com.sliit.wellness.R.string.app_name)}\nVersion: $versionName")
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }

    private fun applyHydrationState(enabled: Boolean, schedule: Boolean) {
        if (enabled) {
            if (schedule) ReminderScheduler.scheduleHydration(requireContext())
        } else {
            ReminderScheduler.cancelHydration(requireContext())
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
