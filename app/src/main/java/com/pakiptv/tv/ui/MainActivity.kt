package com.pakiptv.tv.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.pakiptv.tv.data.Channel
import com.pakiptv.tv.data.PlaylistRepository
import com.pakiptv.tv.databinding.ActivityMainBinding
import com.pakiptv.tv.player.PlayerActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ChannelAdapter
    private var allChannels: List<Channel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ChannelAdapter { channel ->
            val intent = Intent(this, PlayerActivity::class.java).apply {
                putExtra(PlayerActivity.EXTRA_CHANNEL_NAME, channel.name)
                putExtra(PlayerActivity.EXTRA_STREAM_URL, channel.streamUrl)
                putExtra(PlayerActivity.EXTRA_REFERRER, channel.referrer)
                putExtra(PlayerActivity.EXTRA_USER_AGENT, channel.userAgent)
            }
            startActivity(intent)
        }

        // 5-column grid works well on a 1080p/4K TV screen with remote D-pad navigation
        binding.channelGrid.layoutManager = GridLayoutManager(this, 5)
        binding.channelGrid.adapter = adapter

        binding.retryButton.setOnClickListener { loadChannels() }

        binding.searchInput.doAfterTextChangedCompat { query -> filterChannels(query) }

        loadChannels()
    }

    private fun loadChannels() {
        showLoading()
        lifecycleScope.launch {
            when (val result = PlaylistRepository.loadPakistaniChannels(this@MainActivity)) {
                is PlaylistRepository.Result.Success -> {
                    allChannels = result.channels.sortedBy { it.name.lowercase() }
                    adapter.submitList(allChannels)
                    showContent()
                    if (result.fromCache) {
                        Toast.makeText(
                            this@MainActivity,
                            "Live playlist unreachable — showing saved channel list",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Loaded ${allChannels.size} live channels",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                is PlaylistRepository.Result.Error -> {
                    showError(result.message)
                }
            }
        }
    }

    private fun filterChannels(query: String) {
        val filtered = if (query.isBlank()) {
            allChannels
        } else {
            allChannels.filter { it.name.contains(query, ignoreCase = true) }
        }
        adapter.submitList(filtered)
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.channelGrid.visibility = View.GONE
        binding.errorGroup.visibility = View.GONE
    }

    private fun showContent() {
        binding.progressBar.visibility = View.GONE
        binding.channelGrid.visibility = View.VISIBLE
        binding.errorGroup.visibility = View.GONE
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.channelGrid.visibility = View.GONE
        binding.errorGroup.visibility = View.VISIBLE
        binding.errorText.text = message
    }
}

/** Small helper to avoid pulling in a TextWatcher boilerplate at the call site. */
private fun android.widget.EditText.doAfterTextChangedCompat(action: (String) -> Unit) {
    this.addTextChangedListener(object : android.text.TextWatcher {
        override fun afterTextChanged(s: android.text.Editable?) = action(s?.toString().orEmpty())
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    })
}
