package com.project.pageobjects;

import com.project.config.ER;
import com.project.utilities.Utils;

public class TMLTestPage extends BasePage {

    private String buynowlink = "(//a[@class='button-regular button-2 cta-btn ga-class'][normalize-space()='Book Now'])[5]";
    private String ceativescamoradiobutton = "//*[@data-optionid='Creative_+_S_CAMO']";
    private String hamburgermenu = ".fa.icon-Burger";

    public void clickOnBuyNowLink() throws Exception {
        try {
            Utils.captureSSWithHighlight(buynowlink);
            getPage().click(buynowlink);
        } catch (Exception e) {
            ER.Fail("Unable to click on buy now link using web element: " + buynowlink);
            throw new RuntimeException(e);
        }
    }

    public void clickOnCreativeSCAMORadiobutton() throws Exception {
        try {
            getPage().click(ceativescamoradiobutton);
        } catch (Exception e) {
            ER.Fail("Unable to click on buy now link using web element: " + ceativescamoradiobutton);
            throw new RuntimeException(e);
        }
    }

    public void clickOnHamBurgerMenu() throws Exception {
        try {
            getPage().click(hamburgermenu);
        } catch (Exception e) {
            ER.Fail("Unable to click on buy now link using web element: " + hamburgermenu);
            throw new RuntimeException(e);
        }
    }
}
