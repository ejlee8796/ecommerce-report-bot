package com.company.bi.bot.common.domain;

public enum Site {
    ELEVEN_ST   (1,  "11st",        "11st.co.kr"),
    AK_MALL     (2,  "ak몰",        "akmall.com"),
    AUCTION     (3,  "옥션",        "auction.co.kr"),
    CJ          (4,  "cj",          "cjmall.com"),
    COUPANG     (5,  "쿠팡",        "coupang.com"),
    GMARKET     (6,  "g마켓",       "gmarket.co.kr"),
    HYUNDAI     (7,  "H몰",         "hyundaihmall.com"),
    INTERPARK   (8,  "인터파크",    "interpark.com"),
    LOTTE       (9,  "롯데",        "lotte.com"),
    LOTTE_IMALL (10, "롯데몰",      "lotteimall.com"),
    LOTTE_ON    (11, "롯데온",      "lotteon.com"),
    NAVER_STORE (12, "네이버스토어", "naverstore.com"),
    SSG         (13, "ssg",         "ssg.com");

    public final int id;
    public final String name;
    public final String url;

    Site(int id, String name, String url) {
        this.id = id;
        this.name = name;
        this.url = url;
    }

    public static String refineSiteName(String siteUrl) {
        for (Site site : values()) {
            if (siteUrl.contains(site.url)) return site.name;
        }
        return "not_defined";
    }
}
