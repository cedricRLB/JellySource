// TODO: Update to match your plugin's package name.
package org.godotengine.plugin.android.ironsourcegodot

import android.util.Log
import android.widget.Toast
import com.ironsource.mediationsdk.IronSource
import com.ironsource.mediationsdk.integration.IntegrationHelper
import com.unity3d.mediation.LevelPlay
import com.unity3d.mediation.LevelPlayConfiguration
import com.unity3d.mediation.LevelPlayInitError
import com.unity3d.mediation.LevelPlayInitListener
import com.unity3d.mediation.LevelPlayInitRequest
import org.godotengine.godot.Godot
import org.godotengine.godot.GodotActivity
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.UsedByGodot

class GodotAndroidPlugin(godot: Godot): GodotPlugin(godot) {

    private var activity = godot.getActivity()

    override fun getPluginName() = BuildConfig.GODOT_PLUGIN_NAME

    override fun onMainResume() {
        super.onMainResume()
        IronSource.onResume(activity);
    }

    override fun onMainPause() {
        super.onMainPause()
        IronSource.onPause(activity);
    }

    @UsedByGodot
    fun initJellySource()
    {
        // Init the SDK when implementing the Multiple Ad Units Interstitial and Banner APIs, and Rewarded using legacy APIs
        val legacyAdFormats = listOf(LevelPlay.AdFormat.INTERSTITIAL,LevelPlay.AdFormat.REWARDED, LevelPlay.AdFormat.BANNER)
        val initRequest = LevelPlayInitRequest.Builder("203dfa89d")
            .withLegacyAdFormats(legacyAdFormats)
            .build()
        //check activity value and context fetching
        activity?.let {
            LevelPlay.init(it.baseContext, initRequest, object: LevelPlayInitListener {
                override fun onInitFailed(error: LevelPlayInitError) {
                    //Recommended to initialize again
                }

                override fun onInitSuccess(configuration: LevelPlayConfiguration) {
                    IronSource.setMetaData("is_test_suite", "enable");
                    IronSource.launchTestSuite(it.baseContext);
                    IntegrationHelper.validateIntegration(it.baseContext);
                }
            })
        }
    }

    /**
     * Example showing how to declare a method that's used by Godot.
     *
     * Shows a 'Hello World' toast.
     */
    @UsedByGodot
    fun helloWorld() {
        runOnUiThread {
            Toast.makeText(activity, "Hello World", Toast.LENGTH_LONG).show()
            Log.v(pluginName, "Hello World")
        }
    }
}
