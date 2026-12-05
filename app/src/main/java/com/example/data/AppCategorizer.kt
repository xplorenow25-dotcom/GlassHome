package com.example.data

import android.content.pm.ApplicationInfo
import com.example.model.AppCategory

object AppCategorizer {

  private val exactAndPrefixRules: List<Pair<String, AppCategory>> =
    listOf(
      // Specific Samsung / OEM apps checked before broad system tools fallback
      "com.samsung.android.messaging" to AppCategory.COMMUNICATION,
      "com.samsung.android.dialer" to AppCategory.COMMUNICATION,
      "com.samsung.android.incallui" to AppCategory.COMMUNICATION,
      "com.samsung.android.email" to AppCategory.COMMUNICATION,
      "com.samsung.android.app.notes" to AppCategory.PRODUCTIVITY,
      "com.samsung.android.calendar" to AppCategory.PRODUCTIVITY,
      "com.samsung.android.spay" to AppCategory.FINANCE,
      "com.samsung.android.samsungpass" to AppCategory.FINANCE,
      "com.samsung.android.video" to AppCategory.ENTERTAINMENT,
      "com.sec.android.app.music" to AppCategory.ENTERTAINMENT,
      "com.samsung.android.game" to AppCategory.GAMES,

      // Social
      "com.instagram" to AppCategory.SOCIAL,
      "com.facebook" to AppCategory.SOCIAL,
      "com.snapchat" to AppCategory.SOCIAL,
      "com.zhiliaoapp.musically" to AppCategory.SOCIAL,
      "com.ss.android.ugc.trill" to AppCategory.SOCIAL,
      "com.twitter" to AppCategory.SOCIAL,
      "com.x." to AppCategory.SOCIAL,
      "com.reddit" to AppCategory.SOCIAL,
      "com.pinterest" to AppCategory.SOCIAL,
      "com.linkedin" to AppCategory.SOCIAL,
      "com.tumblr" to AppCategory.SOCIAL,
      "com.quora" to AppCategory.SOCIAL,
      "com.bereal" to AppCategory.SOCIAL,
      "com.threads" to AppCategory.SOCIAL,

      // Communication
      "com.whatsapp" to AppCategory.COMMUNICATION,
      "org.telegram" to AppCategory.COMMUNICATION,
      "com.discord" to AppCategory.COMMUNICATION,
      "com.viber" to AppCategory.COMMUNICATION,
      "com.skype" to AppCategory.COMMUNICATION,
      "jp.naver.line" to AppCategory.COMMUNICATION,
      "com.Slack" to AppCategory.COMMUNICATION,
      "com.slack" to AppCategory.COMMUNICATION,
      "com.google.android.apps.messaging" to AppCategory.COMMUNICATION,
      "com.google.android.dialer" to AppCategory.COMMUNICATION,
      "com.android.dialer" to AppCategory.COMMUNICATION,
      "com.google.android.gm" to AppCategory.COMMUNICATION,
      "com.microsoft.office.outlook" to AppCategory.COMMUNICATION,
      "com.microsoft.teams" to AppCategory.COMMUNICATION,
      "us.zoom" to AppCategory.COMMUNICATION,
      "com.google.android.apps.tachyon" to AppCategory.COMMUNICATION,
      "com.google.android.apps.meetings" to AppCategory.COMMUNICATION,
      "org.thoughtcrime.securesms" to AppCategory.COMMUNICATION,

      // Entertainment
      "com.google.android.youtube" to AppCategory.ENTERTAINMENT,
      "com.google.android.apps.youtube.music" to AppCategory.ENTERTAINMENT,
      "com.netflix" to AppCategory.ENTERTAINMENT,
      "com.spotify" to AppCategory.ENTERTAINMENT,
      "com.amazon.avod" to AppCategory.ENTERTAINMENT,
      "com.disney" to AppCategory.ENTERTAINMENT,
      "in.startv.hotstar" to AppCategory.ENTERTAINMENT,
      "com.apple.android.music" to AppCategory.ENTERTAINMENT,
      "tv.twitch" to AppCategory.ENTERTAINMENT,
      "com.soundcloud" to AppCategory.ENTERTAINMENT,
      "com.hbo" to AppCategory.ENTERTAINMENT,
      "com.plexapp" to AppCategory.ENTERTAINMENT,
      "com.pandora" to AppCategory.ENTERTAINMENT,
      "com.gaana" to AppCategory.ENTERTAINMENT,
      "com.jio.media" to AppCategory.ENTERTAINMENT,
      "com.mxtech.videoplayer" to AppCategory.ENTERTAINMENT,
      "org.videolan.vlc" to AppCategory.ENTERTAINMENT,

      // Productivity
      "com.google.android.apps.docs" to AppCategory.PRODUCTIVITY,
      "com.microsoft.office" to AppCategory.PRODUCTIVITY,
      "com.microsoft.word" to AppCategory.PRODUCTIVITY,
      "com.microsoft.excel" to AppCategory.PRODUCTIVITY,
      "com.microsoft.powerpoint" to AppCategory.PRODUCTIVITY,
      "com.notion" to AppCategory.PRODUCTIVITY,
      "md.obsidian" to AppCategory.PRODUCTIVITY,
      "com.todoist" to AppCategory.PRODUCTIVITY,
      "com.google.android.keep" to AppCategory.PRODUCTIVITY,
      "com.google.android.calendar" to AppCategory.PRODUCTIVITY,
      "com.evernote" to AppCategory.PRODUCTIVITY,
      "com.trello" to AppCategory.PRODUCTIVITY,
      "com.asana" to AppCategory.PRODUCTIVITY,
      "com.dropbox" to AppCategory.PRODUCTIVITY,
      "com.google.android.apps.drive" to AppCategory.PRODUCTIVITY,
      "com.microsoft.skydrive" to AppCategory.PRODUCTIVITY,
      "com.adobe.reader" to AppCategory.PRODUCTIVITY,
      "com.intsig.camscanner" to AppCategory.PRODUCTIVITY,

      // Games
      "com.supercell" to AppCategory.GAMES,
      "com.king." to AppCategory.GAMES,
      "com.mojang" to AppCategory.GAMES,
      "com.roblox" to AppCategory.GAMES,
      "com.tencent.ig" to AppCategory.GAMES,
      "com.pubg" to AppCategory.GAMES,
      "com.activision" to AppCategory.GAMES,
      "com.ea." to AppCategory.GAMES,
      "com.epicgames" to AppCategory.GAMES,
      "com.nianticlabs" to AppCategory.GAMES,
      "com.kiloo" to AppCategory.GAMES,
      "com.outfit7" to AppCategory.GAMES,
      "com.rovio" to AppCategory.GAMES,
      "com.miniclip" to AppCategory.GAMES,
      "com.gameloft" to AppCategory.GAMES,
      "com.innersloth" to AppCategory.GAMES,
      "com.miHoYo" to AppCategory.GAMES,
      "com.hoyoverse" to AppCategory.GAMES,

      // Finance
      "com.phonepe" to AppCategory.FINANCE,
      "net.one97.paytm" to AppCategory.FINANCE,
      "com.google.android.apps.nbu.paisa.user" to AppCategory.FINANCE,
      "com.paypal" to AppCategory.FINANCE,
      "com.dreamplug.androidapp" to AppCategory.FINANCE,
      "com.intuit" to AppCategory.FINANCE,
      "com.robinhood" to AppCategory.FINANCE,
      "com.coinbase" to AppCategory.FINANCE,
      "com.venmo" to AppCategory.FINANCE,
      "com.squareup.cash" to AppCategory.FINANCE,
      "com.chase" to AppCategory.FINANCE,
      "com.bankofamerica" to AppCategory.FINANCE,
      "com.wellsfargo" to AppCategory.FINANCE,
      "com.revolut" to AppCategory.FINANCE,
      "com.wise" to AppCategory.FINANCE,
      "in.org.npci.upiapp" to AppCategory.FINANCE,
      "com.sbi" to AppCategory.FINANCE,
      "com.icicibank" to AppCategory.FINANCE,
      "com.axis" to AppCategory.FINANCE,
      "com.hdfc" to AppCategory.FINANCE,

      // Shopping
      "com.amazon" to AppCategory.SHOPPING,
      "com.flipkart" to AppCategory.SHOPPING,
      "com.myntra" to AppCategory.SHOPPING,
      "com.ebay" to AppCategory.SHOPPING,
      "com.shopify" to AppCategory.SHOPPING,
      "com.alibaba" to AppCategory.SHOPPING,
      "com.aliexpress" to AppCategory.SHOPPING,
      "com.meesho" to AppCategory.SHOPPING,
      "com.nykaa" to AppCategory.SHOPPING,
      "com.ajio" to AppCategory.SHOPPING,
      "com.walmart" to AppCategory.SHOPPING,
      "com.target" to AppCategory.SHOPPING,
      "com.etsy" to AppCategory.SHOPPING,
      "com.ikea" to AppCategory.SHOPPING,
      "com.snapdeal" to AppCategory.SHOPPING,
      "com.bigbasket" to AppCategory.SHOPPING,
      "com.zeptonow" to AppCategory.SHOPPING,
      "in.swiggy" to AppCategory.SHOPPING,
      "com.application.zomato" to AppCategory.SHOPPING,

      // Travel
      "com.ubercab" to AppCategory.TRAVEL,
      "com.olacabs" to AppCategory.TRAVEL,
      "com.airbnb" to AppCategory.TRAVEL,
      "com.booking" to AppCategory.TRAVEL,
      "com.google.android.apps.maps" to AppCategory.TRAVEL,
      "com.waze" to AppCategory.TRAVEL,
      "com.tripadvisor" to AppCategory.TRAVEL,
      "com.makemytrip" to AppCategory.TRAVEL,
      "com.goibibo" to AppCategory.TRAVEL,
      "com.ixigo" to AppCategory.TRAVEL,
      "com.expedia" to AppCategory.TRAVEL,
      "com.skyscanner" to AppCategory.TRAVEL,
      "com.lyft" to AppCategory.TRAVEL,
      "me.lyft" to AppCategory.TRAVEL,
      "com.grabtaxi" to AppCategory.TRAVEL,
      "com.rapido" to AppCategory.TRAVEL,
      "com.redbus" to AppCategory.TRAVEL,
      "com.irctc" to AppCategory.TRAVEL,

      // Tools & System Utilities (including Samsung One UI tools)
      "com.samsung.android" to AppCategory.TOOLS,
      "com.sec.android" to AppCategory.TOOLS,
      "com.android.settings" to AppCategory.TOOLS,
      "com.google.android.settings" to AppCategory.TOOLS,
      "com.google.android.calculator" to AppCategory.TOOLS,
      "com.google.android.deskclock" to AppCategory.TOOLS,
      "com.android.camera" to AppCategory.TOOLS,
      "com.google.android.GoogleCamera" to AppCategory.TOOLS,
      "com.google.android.apps.photos" to AppCategory.TOOLS,
      "com.google.android.contacts" to AppCategory.TOOLS,
      "com.android.contacts" to AppCategory.TOOLS,
      "com.android.vending" to AppCategory.TOOLS,
      "com.android.chrome" to AppCategory.TOOLS,
      "org.mozilla.firefox" to AppCategory.TOOLS,
      "com.brave.browser" to AppCategory.TOOLS,
      "com.opera" to AppCategory.TOOLS,
      "com.google.android.apps.nbu.files" to AppCategory.TOOLS,
      "com.google.android.googlequicksearchbox" to AppCategory.TOOLS,
    )

  /**
   * Resolves category strictly in order:
   * 1. User manual override (saved in DataStore)
   * 2. ApplicationInfo.category
   * 3. Package-name prefix map
   * 4. Other
   */
  fun categorize(
    packageName: String,
    systemCategory: Int,
    overrides: Map<String, AppCategory>,
  ): AppCategory {
    overrides[packageName]?.let { return it }

    mapSystemCategory(systemCategory)?.let { return it }

    exactAndPrefixRules.firstOrNull { (prefix, _) ->
      packageName.startsWith(prefix, ignoreCase = true)
    }?.let { return it.second }

    return AppCategory.OTHER
  }

  private fun mapSystemCategory(systemCategory: Int): AppCategory? {
    return when (systemCategory) {
      ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
      ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
      ApplicationInfo.CATEGORY_VIDEO,
      ApplicationInfo.CATEGORY_AUDIO,
      ApplicationInfo.CATEGORY_IMAGE -> AppCategory.ENTERTAINMENT
      ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
      ApplicationInfo.CATEGORY_NEWS -> AppCategory.SOCIAL
      ApplicationInfo.CATEGORY_MAPS -> AppCategory.TRAVEL
      ApplicationInfo.CATEGORY_ACCESSIBILITY -> AppCategory.TOOLS
      else -> null
    }
  }
}
