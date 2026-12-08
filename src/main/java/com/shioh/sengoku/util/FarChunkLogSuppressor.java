package com.shioh.sengoku.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.Filter.Result;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.filter.AbstractFilter;

public final class FarChunkLogSuppressor {
   private static volatile boolean installed = false;

   private FarChunkLogSuppressor() {
   }

   public static synchronized void install() {
      if (!installed) {
         installed = true;
         LoggerContext ctx = (LoggerContext)LogManager.getContext(false);
         Configuration config = ctx.getConfiguration();
         LoggerConfig rootConfig = config.getRootLogger();
         rootConfig.addFilter(new FarChunkLogSuppressor.FarChunkFilter());
         ctx.updateLoggers();
      }
   }

   private static final class FarChunkFilter extends AbstractFilter {
      private static final String NEEDLE = "Detected setBlock in a far chunk";

      public Result filter(LogEvent event) {
         return this.matches(event) ? Result.DENY : Result.NEUTRAL;
      }

      private boolean matches(LogEvent event) {
         if (event != null && event.getMessage() != null) {
            String formatted = event.getMessage().getFormattedMessage();
            return formatted != null && formatted.startsWith("Detected setBlock in a far chunk");
         } else {
            return false;
         }
      }
   }
}
