package org.godotengine.plugin.android.ironsourcegodot

import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import androidx.core.view.allViews
import com.ironsource.mediationsdk.IronSource
import com.ironsource.mediationsdk.adunit.adapter.utility.AdInfo
import com.ironsource.mediationsdk.integration.IntegrationHelper
import com.ironsource.mediationsdk.logger.IronSourceError
import com.ironsource.mediationsdk.model.Placement
import com.ironsource.mediationsdk.sdk.LevelPlayRewardedVideoListener
import com.unity3d.mediation.LevelPlay
import com.unity3d.mediation.LevelPlayAdError
import com.unity3d.mediation.LevelPlayAdInfo
import com.unity3d.mediation.LevelPlayAdSize
import com.unity3d.mediation.LevelPlayConfiguration
import com.unity3d.mediation.LevelPlayInitError
import com.unity3d.mediation.LevelPlayInitListener
import com.unity3d.mediation.LevelPlayInitRequest
import com.unity3d.mediation.banner.LevelPlayBannerAdView
import com.unity3d.mediation.banner.LevelPlayBannerAdViewListener
import com.unity3d.mediation.interstitial.LevelPlayInterstitialAd
import com.unity3d.mediation.interstitial.LevelPlayInterstitialAdListener
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.UsedByGodot


class IronSourceGodot(godot: Godot): GodotPlugin(godot) {

    private var activity = godot.getActivity()

    private var m_rewardedAdPlacementName = ""
    private var m_interstitialPlacementId = ""
    private var m_bannerPlacementId = ""

    @UsedByGodot
    fun initJellySource(p_appKey : String, p_rewardedPlacementName: String, p_interstitialPlacementId: String, p_bannerPlacementId : String)
    {
        m_rewardedAdPlacementName = p_rewardedPlacementName
        m_interstitialPlacementId = p_interstitialPlacementId
        m_bannerPlacementId = p_bannerPlacementId

        IronSource.setMetaData("is_test_suite", "enable");
        // Init the SDK when implementing the Multiple Ad Units Interstitial and Banner APIs, and Rewarded using legacy APIs
        val legacyAdFormats = listOf(LevelPlay.AdFormat.INTERSTITIAL,LevelPlay.AdFormat.REWARDED, LevelPlay.AdFormat.BANNER)
        val initRequest = LevelPlayInitRequest.Builder(p_appKey)
            .withLegacyAdFormats(legacyAdFormats)
            .build()
        //check activity value and context fetching
        activity?.let {
            LevelPlay.init(it.baseContext, initRequest, object: LevelPlayInitListener {
                override fun onInitFailed(error: LevelPlayInitError) {
                    Log.v(pluginName, "Initialization failed");
                }

                override fun onInitSuccess(configuration: LevelPlayConfiguration) {
                    IronSource.setMetaData("is_test_suite", "enable");
                    IronSource.setMetaData("Vungle_coppa","false");
                    IronSource.setMetaData("InMobi_AgeRestricted","false");
                    IronSource.setMetaData("AdMob_TFCD","false");
                    IronSource.setMetaData("AdMob_TFUA","false");
                    IronSource.setMetaData("Yandex_COPPA","false");
                    IronSource.setAdaptersDebug(true);
                    IronSource.launchTestSuite(it.baseContext);
                    IntegrationHelper.validateIntegration(it.baseContext);

                    //Listeners
                    initInterstitalListener();
                    initRewardedListener();
                    initBannerListener();

                    Log.v(pluginName, "Jelly source plugin initialization success");
                }
            })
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
        Log.v(pluginName, "Rewarded listener initialization success");
    }

    @UsedByGodot
    fun showRewardedVideo() {
        if(IronSource.isRewardedVideoAvailable()) {
            IronSource.showRewardedVideo(m_rewardedAdPlacementName);
        }
    }

    //////////////////// Interstitial

    private var mInterstitialAd = LevelPlayInterstitialAd(m_interstitialPlacementId)

    fun initInterstitalListener() {
        mInterstitialAd = LevelPlayInterstitialAd(m_interstitialPlacementId)
        mInterstitialAd.setListener(object : LevelPlayInterstitialAdListener {
            override fun onAdLoaded(adInfo: LevelPlayAdInfo) {
                Log.v(pluginName, "Inter loaded successfully");
            }

            override fun onAdLoadFailed(error: LevelPlayAdError) {
                Log.v(pluginName, "Inter load failed : " + error.getErrorMessage());
            }

            override fun onAdDisplayed(adInfo: LevelPlayAdInfo) {
                Log.v(pluginName, "Showing interstitial");
            }

            override fun onAdDisplayFailed(
                error: LevelPlayAdError,
                adInfo: LevelPlayAdInfo
            ) {
                Log.v(pluginName, "Inter displaying failed : " + error.getErrorMessage());
            }

            override fun onAdClosed(adInfo: LevelPlayAdInfo) {
                Log.v(pluginName, "Interstitial ad closed");
            }
        })
        Log.v(pluginName, "Interstitial listener initialization success");
    }

    @UsedByGodot
    fun loadInterstitial() {
        mInterstitialAd.loadAd()
    }

    @UsedByGodot
    fun showInterstitialAd() {
        // Check that ad is ready
        if (mInterstitialAd.isAdReady()) {
            if(!LevelPlayInterstitialAd.isPlacementCapped("interstitial_transition")) {
                // Show ad
                activity?.let { mInterstitialAd.showAd(it, "interstitial_transition") }
            }
            else{
                Log.v(pluginName, "Inter placement capped");
            }
        }
        else{
            Log.v(pluginName, "Inter not ready");
            loadInterstitial();
        }
    }

    //////////////////// Banner

    private var levelPlayBanner = activity?.let { LevelPlayBannerAdView(it.baseContext, m_bannerPlacementId) }

    fun initBannerListener() {
        levelPlayBanner = activity?.let { LevelPlayBannerAdView(it.baseContext, m_bannerPlacementId) }
        levelPlayBanner?.setBannerListener(object: LevelPlayBannerAdViewListener {
            override fun onAdLoaded(adInfo: LevelPlayAdInfo) {
                Log.v(pluginName, "Banner loaded successfully");
            }

            override fun onAdLoadFailed(error: LevelPlayAdError) {
                Log.v(pluginName, "Banner load failed : " + error.getErrorMessage());
            }

            override fun onAdDisplayed(adInfo: LevelPlayAdInfo) {
                Log.v(pluginName, "Showing banner");
            }

            override fun onAdDisplayFailed(adInfo: LevelPlayAdInfo, error: LevelPlayAdError) {
                Log.v(pluginName, "Banner displaying failed : " + error.getErrorMessage());
            }
        })
        levelPlayBanner?.setAdSize(LevelPlayAdSize.BANNER) // default to banner
        Log.v(pluginName, "Banner listener initialization success");
    }

    @UsedByGodot
    fun setBannerSize(p_bannerSize : Int) {
        when(p_bannerSize) {
            1 -> levelPlayBanner?.setAdSize(LevelPlayAdSize.BANNER)
            2 -> levelPlayBanner?.setAdSize(LevelPlayAdSize.LARGE)
            3 -> levelPlayBanner?.setAdSize(LevelPlayAdSize.MEDIUM_RECTANGLE)
            else -> levelPlayBanner?.setAdSize(LevelPlayAdSize.BANNER)
        }
    }

    @UsedByGodot
    fun loadBanner() {
        levelPlayBanner?.loadAd()
    }

    @UsedByGodot
    fun showBanner() {
    }

    @UsedByGodot
    fun destroyBanner() {
        levelPlayBanner?.destroy();
    }


    /*
        OTHER METHODS
     */

    override fun getPluginName() = "IronSourceGodot"

    override fun onMainResume() {
        super.onMainResume()
        IronSource.onResume(activity);
    }

    override fun onMainPause() {
        super.onMainPause()
        IronSource.onPause(activity);
    }
}
