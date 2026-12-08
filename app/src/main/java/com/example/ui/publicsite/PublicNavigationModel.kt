package com.example.ui.publicsite

enum class PublicSection(val title: String, val slugPath: String) {
    HOME("Home", "/"),
    PORTFOLIO("My Portfolio", "/portfolio"),
    CATEGORIES("Design Categories", "/categories"),
    SERVICES("Services", "/services"),
    RATE_CARD("Rate Card", "/rate-card"),
    CLIENTS("Clients & Companies", "/clients"),
    TESTIMONIALS("Testimonials", "/testimonials"),
    ABOUT("About Us", "/about"),
    CONTACT("Contact Us", "/contact")
}
