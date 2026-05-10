package com.autoanswer.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.autoanswer.app.data.model.AppConfig
import com.autoanswer.app.data.repository.ConfigRepository
import com.autoanswer.app.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var configRepository: ConfigRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configRepository = ConfigRepository(this)
        loadConfig()

        binding.btnSave.setOnClickListener {
            saveConfig()
        }
    }

    private fun loadConfig() {
        val config = configRepository.getConfig()
        binding.etApiKey.setText(config.apiKey)
        binding.etBaseUrl.setText(config.baseUrl)
        binding.etModel.setText(config.model)
        binding.switchEnableSearch.isChecked = config.enableSearch
        binding.etScanInterval.setText(config.scanInterval.toString())
    }

    private fun saveConfig() {
        val config = AppConfig(
            apiKey = binding.etApiKey.text.toString().trim(),
            baseUrl = binding.etBaseUrl.text.toString().trim(),
            model = binding.etModel.text.toString().trim(),
            enableSearch = binding.switchEnableSearch.isChecked,
            scanInterval = binding.etScanInterval.text.toString().toFloatOrNull() ?: 1.0f,
            captureRegion = configRepository.getCaptureRegion()
        )

        configRepository.saveConfig(config)
        Toast.makeText(this, "配置已保存", Toast.LENGTH_SHORT).show()
        finish()
    }
}
