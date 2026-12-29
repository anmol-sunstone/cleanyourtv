package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BoomsTest {

    @Test
    public void everyBoomIsLoudAtItsStartAndEndsInSilence() {
        for (int kind = 0; kind < Booms.KINDS; kind++) {
            short[] pcm = Booms.synth(kind, 2027L + kind);
            int peak = 0, peakAt = 0;
            for (int i = 0; i < pcm.length; i++) {
                if (Math.abs(pcm[i]) > peak) {
                    peak = Math.abs(pcm[i]);
                    peakAt = i;
                }
            }
            assertTrue("kind " + kind + " peaks at " + peak, peak > 28000 && peak < 30000);
            assertTrue("kind " + kind + " peaks at sample " + peakAt, peakAt < Booms.RATE / 2);
            assertEquals(0, pcm[pcm.length - 1]);
            double early = 0, late = 0;
            for (int i = 0; i < Booms.RATE / 4; i++) {
                early += Math.abs(pcm[i]);
                late += Math.abs(pcm[pcm.length - 1 - i]);
            }
            assertTrue("kind " + kind + " dies away", late < early / 8);
        }
    }
}
