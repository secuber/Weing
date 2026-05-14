package org.thoughtcrime.securesms.util.dynamiclanguage;

import android.content.Context;
import android.content.res.Configuration;

import androidx.annotation.NonNull;

import org.thoughtcrime.securesms.util.TextSecurePreferences;

import java.util.Locale;

/**
 * Updates a context with an alternative language.
 */
public final class DynamicLanguageContextWrapper {
  private DynamicLanguageContextWrapper() {}

  public static void prepareOverrideConfiguration(@NonNull Context context, @NonNull Configuration base) {
    Locale newLocale = getUsersSelectedLocale(context);
    Locale newCNLocale = new Locale("zh", "CN"); // 设置为简体中文（中国大陆地区）

//    Locale.setDefault(newLocale);
    Locale.setDefault(newCNLocale);
    System.out.println("-----DynamicLanguageContextWrapper 设置地域:" + newLocale.getCountry());
//    base.setLocale(newLocale);
    base.setLocale(newCNLocale);
  }

  @SuppressWarnings("deprecated")
  public static @NonNull Locale getUsersSelectedLocale(@NonNull Context context) {
    String language = TextSecurePreferences.getLanguage(context);
    return LocaleParser.findBestMatchingLocaleForLanguage(language);
  }

  public static void updateContext(@NonNull Context base) {
    Configuration config = base.getResources().getConfiguration();

    prepareOverrideConfiguration(base, config);
  }
}
