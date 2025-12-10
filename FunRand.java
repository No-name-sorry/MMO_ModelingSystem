package src;

import java.util.Random;

public class FunRand {
    public FunRand() {
    }

    public static double Exp(double var0) {
        double var2;
        for(var2 = 0.0; var2 == 0.0; var2 = Math.random()) {
        }

        var2 = -var0 * Math.log(var2);
        return var2;
    }

    public static double Unif(double var0, double var2) {
        double var4;
        for(var4 = 0.0; var4 == 0.0; var4 = Math.random()) {
        }

        var4 = var0 + var4 * (var2 - var0);
        return var4;
    }

    public static double Norm(double var0, double var2) {
        Random var6 = new Random();
        double var4 = var0 + var2 * var6.nextGaussian();
        return var4;
    }
}
