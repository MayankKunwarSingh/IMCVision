package com.DevIndraMaya.myapplication.network;

import com.DevIndraMaya.myapplication.BuildConfig;

public class Config {
    // Keys safely accessed via BuildConfig (from local.properties)
    public static final String RAPID_API_KEY = BuildConfig.RAPID_API_KEY;
    public static final String RAPID_API_HOST = "jsearch.p.rapidapi.com";

    // Adzuna API credentials
    public static final String ADZUNA_APP_ID = BuildConfig.ADZUNA_APP_ID;
    public static final String ADZUNA_APP_KEY = BuildConfig.ADZUNA_APP_KEY;

    // Groq LLM API Keys
    public static final String GROQ_CHATBOT_KEY = BuildConfig.GROQ_KEY_1;
    public static final String GROQ_INTERVIEW_KEY = BuildConfig.GROQ_KEY_2;
    
    public static final String GROQ_BASE_URL = "https://api.groq.com/openai/v1/";
}
