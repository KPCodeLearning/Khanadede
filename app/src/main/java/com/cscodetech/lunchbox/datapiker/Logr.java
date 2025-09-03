package com.cscodetech.lunchbox.datapiker;

import android.util.Log;

import com.cscodetech.lunchbox.BuildConfig;


/** Log utility class to handle the log tag and DEBUG-only logging. */
final class Logr {
  public static void d(String message) {
    if (BuildConfig.DEBUG) {
      Log.d("DateTimePicker", message);
    }
  }

  public static void d(String message, Object... args) {
    if (BuildConfig.DEBUG) {
      d(String.format(message, args));
    }
  }
}
