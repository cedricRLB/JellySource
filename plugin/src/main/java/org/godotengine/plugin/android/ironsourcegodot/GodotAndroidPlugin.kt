// TODO: Update to match your plugin's package name.
package org.godotengine.plugin.android.ironsourcegodot

import android.util.Log
import android.widget.Toast
import com.ironsource.mediationsdk.IronSource
import com.ironsource.mediationsdk.adunit.adapter.utility.AdInfo
import com.ironsource.mediationsdk.integration.IntegrationHelper
import com.ironsource.mediationsdk.logger.IronSourceError
import com.ironsource.mediationsdk.model.Placement
import com.ironsource.mediationsdk.sdk.LevelPlayRewardedVideoListener
import com.unity3d.mediation.LevelPlay
import com.unity3d.mediation.LevelPlayAdError
import com.unity3d.mediation.LevelPlayAdInfo
import com.unity3d.mediation.LevelPlayConfiguration
import com.unity3d.mediation.LevelPlayInitError
import com.unity3d.mediation.LevelPlayInitListener
import com.unity3d.mediation.LevelPlayInitRequest
import com.unity3d.mediation.interstitial.LevelPlayInterstitialAd
import com.unity3d.mediation.interstitial.LevelPlayInterstitialAdListener
import org.godotengine.godot.Godot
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
        IronSource.setMetaData("is_test_suite", "enable");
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
                    IronSource.setMetaData("Vungle_coppa","false");
                    IronSource.setMetaData("InMobi_AgeRestricted","false");
                    IronSource.setMetaData("AdMob_TFCD","false");
                    IronSource.setMetaData("AdMob_TFUA","false");
                    IronSource.setAdaptersDebug(true);
                    IronSource.launchTestSuite(it.baseContext);
                    IntegrationHelper.validateIntegration(it.baseContext);

                    //Listeners
                    initInterstitalListener()
                    initRewardedListener()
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

    //////////////////// Rewarded

    fun initRewardedListener() {
        IronSource.setLevelPlayRewardedVideoListener(object : LevelPlayRewardedVideoListener {
            // Indicates that there's an available ad.
            // The adInfo object includes information about the ad that was loaded successfully
            // Use this callback instead of onRewardedVideoAvailabilityChanged(true)
            override fun onAdAvailable(adInfo: AdInfo) {}

            // Indicates that no ads are available to be displayed
            // Use this callback instead of onRewardedVideoAvailabilityChanged(false)
            override fun onAdUnavailable() {}

            // The Rewarded Video ad view has opened. Your activity will loose focus
            override fun onAdOpened(adInfo: AdInfo) {}

            // The Rewarded Video ad view is about to be closed. Your activity will regain its focus
            override fun onAdClosed(adInfo: AdInfo) {}

            // The user completed to watch the video, and should be rewarded.
            // The placement parameter will include the reward data.
            // When using server-to-server callbacks, you may ignore this event and wait for the ironSource server callback
            override fun onAdRewarded(placement: Placement?, adInfo: AdInfo?) {}

            // The rewarded video ad was failed to show
            override fun onAdShowFailed(error: IronSourceError, adInfo: AdInfo) {}

            // Invoked when the video ad was clicked.
            // This callback is not supported by all networks, and we recommend using it
            // only if it's supported by all networks you included in your build
            override fun onAdClicked(placement: Placement?, adInfo: AdInfo?) {}
        })
    }

    @UsedByGodot
    fun displayRewardedVideo() {
        if(IronSource.isRewardedVideoAvailable()) {
            IronSource.showRewardedVideo("Rewarded");
        }
    }

    //////////////////// Interstitial

    private var mInterstitialAd = LevelPlayInterstitialAd("5q8b75wkn1ng7k5p")
    fun initInterstitalListener() {
        mInterstitialAd = LevelPlayInterstitialAd("5q8b75wkn1ng7k5p")
        mInterstitialAd.setListener(object : LevelPlayInterstitialAdListener {
            override fun onAdLoaded(levelPlayAdInfo: LevelPlayAdInfo) {
                Toast.makeText(activity, "Inter loaded sucessfully", Toast.LENGTH_LONG).show()
            }

            override fun onAdLoadFailed(levelPlayAdError: LevelPlayAdError) {
                Toast.makeText(activity, "Inter loaded failed", Toast.LENGTH_LONG).show()
            }

            override fun onAdDisplayed(levelPlayAdInfo: LevelPlayAdInfo) {
                // Ad was displayed and visible on screen
            }

            override fun onAdDisplayFailed(
                levelPlayAdError: LevelPlayAdError,
                levelPlayAdInfo: LevelPlayAdInfo
            ) {
                Toast.makeText(activity, "Inter displaying failed", Toast.LENGTH_LONG).show()
                loadInterstitial()
            }

            override fun onAdClosed(levelPlayAdInfo: LevelPlayAdInfo) {
                loadInterstitial()
            }
        })
    }

    @UsedByGodot
    fun loadInterstitial() {
        mInterstitialAd.loadAd()
    }
    @UsedByGodot
    fun showInterstitialAd() {
        // Check that ad is ready
        if (mInterstitialAd.isAdReady()) {
            // Show ad
            activity?.let { mInterstitialAd.showAd(it) }
        }
    }
}
