package com.demoqa.frontend.tests;

import com.demoqa.config.ConfigManager;
import com.demoqa.frontend.core.BaseUiTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class UiInfrastructureSmokeTest extends BaseUiTest {

    @Test
    public void browserShouldOpenDemoQa() {

        String baseUrl = ConfigManager.get("base.url");

        getDriver().get(baseUrl);

        String actualUrl = getDriver().getCurrentUrl();

        Assert.assertTrue(
                actualUrl.startsWith(baseUrl),
                "Unexpected URL: " + actualUrl
        );
    }
}
