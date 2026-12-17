package com.syatiku.dangerzone.util;

import java.util.Locale;

public final class Numbers {
   private Numbers() {
   }

   public static double clamp(double var0, double var2, double var4) {
      if (Double.isNaN(var0) || Double.isInfinite(var0)) {
         return var2;
      } else if (var4 < var2) {
         return var2;
      } else if (var0 < var2) {
         return var2;
      } else {
         return var0 > var4 ? var4 : var0;
      }
   }

   public static int clampInt(int var0, int var1, int var2) {
      if (var2 < var1) {
         return var1;
      } else if (var0 < var1) {
         return var1;
      } else {
         return var0 > var2 ? var2 : var0;
      }
   }

   public static double safeDiv(double var0, double var2, double var4) {
      if (var2 != 0.0 && !Double.isNaN(var2) && !Double.isInfinite(var2)) {
         double var6 = var0 / var2;
         return !Double.isNaN(var6) && !Double.isInfinite(var6) ? var6 : var4;
      } else {
         return var4;
      }
   }

   public static double safeMultiplier(double var0, double var2) {
      return !Double.isNaN(var0) && !Double.isInfinite(var0) && !(var0 <= 0.0) ? var0 : var2;
   }

   public static double nonNegative(double var0, double var2) {
      return !Double.isNaN(var0) && !Double.isInfinite(var0) && !(var0 < 0.0) ? var0 : var2;
   }

   public static int atLeastOneTick(int var0, int var1) {
      return var0 >= 1 ? var0 : var1;
   }

   public static String round1(double var0) {
      return String.format(Locale.ROOT, "%.1f", var0);
   }
}
