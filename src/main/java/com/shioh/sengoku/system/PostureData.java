package com.shioh.sengoku.system;

public class PostureData {
   private int posture;
   private int maxPosture;
   public static final PostureData EMPTY = new PostureData(0, 0);

   public PostureData(int posture, int maxPosture) {
      this.posture = posture;
      this.maxPosture = maxPosture;
   }

   public int getPosture() {
      return this.posture;
   }

   public void setPosture(int posture) {
      this.posture = Math.max(0, Math.min(posture, this.maxPosture));
   }

   public void damage(int amount) {
      this.setPosture(this.posture - amount);
   }

   public void regenerate(int amount) {
      this.setPosture(this.posture + amount);
   }

   public boolean isBroken() {
      return this.posture <= 0;
   }

   public int getMaxPosture() {
      return this.maxPosture;
   }

   public void reset() {
      this.posture = this.maxPosture;
   }
}
