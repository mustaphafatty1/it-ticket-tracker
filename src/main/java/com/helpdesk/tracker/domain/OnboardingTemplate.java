package com.helpdesk.tracker.domain;

import java.util.List;

public final class OnboardingTemplate {

    public record Item(OnboardingArea area, String title, String details) {
    }

    public static final List<Item> ITEMS = List.of(
            new Item(OnboardingArea.ACCOUNT, "Create the directory account",
                    "Add the hire to the company directory and set a temporary password."),
            new Item(OnboardingArea.ACCOUNT, "Create the email mailbox",
                    "Provision the mailbox and add the hire to the team list."),
            new Item(OnboardingArea.ACCOUNT, "Enroll multi-factor authentication",
                    "Register a company MFA method before day one."),
            new Item(OnboardingArea.HARDWARE, "Assign a laptop",
                    "Match the standard build for the role and record the asset tag."),
            new Item(OnboardingArea.HARDWARE, "Install the standard image",
                    "Image the laptop and confirm the baseline software."),
            new Item(OnboardingArea.HARDWARE, "Issue peripherals",
                    "Headset, dock, and keyboard, when the role needs them."),
            new Item(OnboardingArea.ACCESS, "Grant VPN access",
                    "Add the hire to the remote-access group."),
            new Item(OnboardingArea.ACCESS, "Grant line-of-business access",
                    "Request the applications listed by the hiring manager."),
            new Item(OnboardingArea.ACCESS, "Request a building badge",
                    "Submit the badge request for the start-date site.")
    );

    private OnboardingTemplate() {
    }
}
