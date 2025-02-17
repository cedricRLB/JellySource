package org.godotengine.plugin.android.ironsourcegodot

import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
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
import org.godotengine.godot.Dictionary
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot


class IronSourceGodot(godot: Godot): GodotPlugin(godot) {

    private lateinit var consentInformation: ConsentInformation

    private var activity = godot.getActivity()

    private var m_rewardedAdPlacementName = ""
    private var m_bannerAdPlacementName = ""
    private var m_interstitialAdPlacementName = ""

    private var m_interstitialUnitId = ""
    private var m_bannerUnitId = ""

    val onJellySourceInitSuccess = SignalInfo("on_jelly_init_success")
    val onJellySourceInitFailed = SignalInfo("on_jelly_init_failed")
    val onRewardedVideoCompleted = SignalInfo("on_rewarded_video_completed", String::class.java, Integer::class.java)
    val onJellySourceUMPInitSuccess = SignalInfo("on_jelly_UMP_init_success")
    val onJellyBannerInitSuccess = SignalInfo("on_jelly_banner_init_success")

    override fun getPluginSignals(): MutableSet<SignalInfo> {
        return mutableSetOf(onJellySourceInitSuccess, onJellySourceInitFailed, onRewardedVideoCompleted, onJellySourceUMPInitSuccess, onJellyBannerInitSuccess);
    }

    @UsedByGodot
    fun initJellySource(p_appKey : String, p_rewardedPlacementName: String, p_interstitialUnitId: String, p_bannerUnitId : String, p_bannerAdPlacementName : String, p_interstitialAdPlacementName : String)
    {
        m_rewardedAdPlacementName = p_rewardedPlacementName

        m_interstitialUnitId = p_interstitialUnitId
        m_bannerUnitId = p_bannerUnitId

        m_bannerAdPlacementName = p_bannerAdPlacementName
        m_interstitialAdPlacementName = p_interstitialAdPlacementName

        aGodotLayout = FrameLayout(getActivity()!!)


        IronSource.setMetaData("is_test_suite", "enable");
        // Init the SDK when implementing the Multiple Ad Units Interstitial and Banner APIs, and Rewarded using legacy APIs
        val legacyAdFormats = listOf(LevelPlay.AdFormat.INTERSTITIAL,LevelPlay.AdFormat.REWARDED, LevelPlay.AdFormat.BANNER)
        val initRequest = LevelPlayInitRequest.Builder(p_appKey)
            .withLegacyAdFormats(legacyAdFormats)
            .build()
        //check activity value and context fetching
        activity?.let {
            IronSource.setMetaData("is_test_suite", "enable");
            IronSource.setMetaData("Vungle_coppa","false");
            IronSource.setMetaData("InMobi_AgeRestricted","false");
            IronSource.setMetaData("AdMob_TFCD","false");
            IronSource.setMetaData("AdMob_TFUA","false");
            IronSource.setMetaData("Yandex_COPPA","false");
            IronSource.setMetaData("is_deviceid_optout","false");
            IronSource.setMetaData("is_child_directed","false");
            IronSource.setMetaData("Google_Family_Self_Certified_SDKS","false");
            IronSource.setMetaData("do_not_sell", "false");

            var params = ConsentRequestParameters.Builder().build()

            consentInformation = UserMessagingPlatform.getConsentInformation(it.baseContext)
            consentInformation.requestConsentInfoUpdate(
                it,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(it) { loadAndShowError ->
                        if(loadAndShowError != null) {
                            Log.v(pluginName, loadAndShowError.message)
                        }
                        emitSignal(godot, pluginName, onJellySourceUMPInitSuccess);
                    }
                },
                {
                    Log.v(pluginName, it.message)
                })

            LevelPlay.init(it.baseContext, initRequest, object: LevelPlayInitListener {
                override fun onInitFailed(error: LevelPlayInitError) {
                    Log.v(pluginName, "Initialization failed");
                    emitSignal(godot, pluginName, onJellySourceInitFailed);
                }

                override fun onInitSuccess(configuration: LevelPlayConfiguration) {
                    IronSource.setAdaptersDebug(true);

                    if(BuildConfig.DEBUG) {
                        IronSource.launchTestSuite(it.baseContext);
                        IntegrationHelper.validateIntegration(it.baseContext);
                    }

                    //Listeners
                    initInterstitalListener();
                    initRewardedListener();

                    emitSignal(godot, pluginName, onJellySourceInitSuccess);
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
            override fun onAdRewarded(placement: Placement?, adInfo: AdInfo?) {
                if (placement != null) {
                    Log.v(pluginName, "Rewarded granted with values : ${placement.rewardName} ${placement.rewardAmount}");
                    emitSignal(godot, pluginName, onRewardedVideoCompleted, placement.rewardName as String, placement.rewardAmount as Int)
                }
                else {
                    emitSignal(godot, pluginName, onRewardedVideoCompleted, "Unknown", 1);
                }
            }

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
        if(consentInformation.canRequestAds() && IronSource.isRewardedVideoAvailable()) {
            IronSource.showRewardedVideo(m_rewardedAdPlacementName);
        }
    }

    //////////////////// Interstitial

    private lateinit var mInterstitialAd : LevelPlayInterstitialAd

    fun initInterstitalListener() {
        mInterstitialAd = LevelPlayInterstitialAd(m_interstitialUnitId)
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
                loadInterstitial()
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
        if (consentInformation.canRequestAds() && mInterstitialAd.isAdReady()) {
            if(!LevelPlayInterstitialAd.isPlacementCapped(m_interstitialAdPlacementName)) {
                // Show ad
                activity?.let { mInterstitialAd.showAd(it, m_interstitialAdPlacementName) }
            }
            else{
                Log.v(pluginName, "Inter placement capped");
            }
        }
        else{
            Log.v(pluginName, "Inter not ready");
        }
    }

    //////////////////// Banner

    private lateinit var levelPlayBanner : LevelPlayBannerAdView
    private var m_bannerSize = LevelPlayAdSize.BANNER
    private lateinit var aGodotLayout : FrameLayout

    private var adContainer: ViewGroup? = null

    @UsedByGodot
    fun createBanner() {
        activity?.runOnUiThread {
            if (adContainer == null) {
                adContainer = FrameLayout(activity!!.baseContext)
                val layoutParams = getLayoutParams()
                activity?.addContentView(adContainer, layoutParams)
            }
            // Créer la bannière
            levelPlayBanner = LevelPlayBannerAdView(activity!!.baseContext, m_bannerUnitId)
            levelPlayBanner.setPlacementName(m_bannerAdPlacementName)

            // Créer et définir la taille adaptative
            levelPlayBanner.setAdSize(m_bannerSize)

            // Ajouter la bannière au conteneur
            adContainer?.addView(levelPlayBanner)

            levelPlayBanner.setBannerListener(object: LevelPlayBannerAdViewListener {
                override fun onAdLoaded(adInfo: LevelPlayAdInfo) {
                    Log.v(pluginName, "Banner loaded successfully");
                    emitSignal(godot, pluginName, onJellyBannerInitSuccess);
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
        }
        Log.v(pluginName, "Banner listener initialization success");
    }

    @UsedByGodot
    fun setBannerSize(p_bannerSize : Int) {
        when(p_bannerSize) {
            1 -> m_bannerSize = LevelPlayAdSize.BANNER
            2 -> m_bannerSize = LevelPlayAdSize.LARGE
            3 -> m_bannerSize = LevelPlayAdSize.MEDIUM_RECTANGLE
            else -> m_bannerSize = LevelPlayAdSize.BANNER
        }
    }

    @UsedByGodot
    fun showBanner() {
        if(consentInformation.canRequestAds() && adContainer != null)
            levelPlayBanner.loadAd()
    }

    @UsedByGodot
    fun destroyBanner() {
        if(adContainer != null)
            levelPlayBanner.destroy();
    }

    @UsedByGodot
    fun getBannerHeigth(): Int {
        if(adContainer != null)
            return adContainer!!.height;
        return 0;
    }

    @UsedByGodot
    fun getBannerWidth(): Int {
        if(adContainer != null)
            return adContainer!!.width;
        return 0;
    }

    @UsedByGodot
    fun resetGDPRConsent() {
        consentInformation.reset()
    }

    private fun getLayoutParams() : FrameLayout.LayoutParams {

        val adParams : FrameLayout.LayoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
        )

        adParams.gravity = Gravity.BOTTOM
        return adParams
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

    @UsedByGodot
    fun hasGDPRConsent(): Boolean {
        return (consentInformation.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED)
    }

    @UsedByGodot
    fun showGDPRConsentModificationMenu() {
        if(hasGDPRConsent()) {
            activity?.let {
                UserMessagingPlatform.showPrivacyOptionsForm(it) { showError ->
                    if (showError != null) {
                        Log.v(pluginName, showError.message);
                    }
                }
            }
        }
    }
}
