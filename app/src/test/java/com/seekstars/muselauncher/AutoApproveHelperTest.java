package com.seekstars.muselauncher;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AutoApproveHelperTest {

    @Test
    public void buildSyncScript_levelsAreSafeAndIdempotent() {
        String stop = AutoApproveHelper.buildSyncScript(AutoApproveHelper.LEVEL_OFF);
        String fg = AutoApproveHelper.buildSyncScript(AutoApproveHelper.LEVEL_FOREGROUND);
        String multi = AutoApproveHelper.buildSyncScript(AutoApproveHelper.LEVEL_MULTI_ACCOUNT);
        String bg = AutoApproveHelper.buildSyncScript(AutoApproveHelper.LEVEL_FULL_BACKGROUND);

        assertTrue(stop.contains("window.__museAutoApprove.stop()"));
        assertFalse(stop.contains("window.__museAutoApprove.start("));

        // [heji 安全补丁] 自动批准锁死关闭：所有等级都只下发停止脚本。
        for (String script : new String[]{fg, multi, bg,
                AutoApproveHelper.buildStartScript(true),
                AutoApproveHelper.buildStartScript(false)}) {
            assertTrue(script.contains("window.__museAutoApprove.stop()"));
            assertFalse(script.contains("window.__museAutoApprove.start("));
        }

        assertEquals(AutoApproveHelper.LEVEL_OFF, AutoApproveHelper.clampLevel(-3));
        assertEquals(AutoApproveHelper.LEVEL_FULL_BACKGROUND, AutoApproveHelper.clampLevel(99));
    }
}
