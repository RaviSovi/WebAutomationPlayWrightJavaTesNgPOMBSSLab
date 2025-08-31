package com.project.pageobjects;

import com.microsoft.playwright.Page;
import com.project.base.DriverFactory;

public abstract class BasePage extends DriverFactory{
    private Page page;

    public BasePage() {
        this.page = DriverFactory.getPage();
    }
}
