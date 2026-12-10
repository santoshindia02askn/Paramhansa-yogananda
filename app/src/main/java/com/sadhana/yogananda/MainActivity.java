package com.sadhana.yogananda;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import com.example.paramahansayogananda.R;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.cardBabaji).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(
                        "महावतार बाबाजी",
                        "क्रिया योग गुरु परंपरा",
                        "ॐ",
                        "महावतार बाबाजी हिमालय की पावन परंपरा के दिव्य गुरु माने जाते हैं। उन्होंने लाहिड़ी महाशय के माध्यम से आधुनिक युग में क्रिया योग विज्ञान का पुनः प्रसार किया।\n\n"
                                + "क्रिया योग साधना श्वास और प्राण ऊर्जा को सूक्ष्म केंद्रों में एकाग्र कर चित्त को शांत और स्थिर करने की विधि है।"
                );
            }
        });

        findViewById(R.id.cardLahiri).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(
                        "लाहिड़ी महाशय",
                        "गृहस्थ योगी व क्रिया योग आचार्य",
                        "ज्योति",
                        "श्यामाचरण लाहिड़ी (लाहिड़ी महाशय) ने दिखाया कि गृहस्थ जीवन और कर्तव्यों के बीच रहते हुए भी गहन आध्यात्मिक साधना और समाधि की स्थिति प्राप्त की जा सकती है।\n\n"
                                + "उन्होंने सभी वर्गों के साधकों के लिए क्रिया योग के द्वार खोले और सरल, अनुशासित जीवन का आदर्श प्रस्तुत किया।"
                );
            }
        });

        findViewById(R.id.cardYukteswar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(
                        "स्वामी श्री युक्तेश्वर गिरि",
                        "ज्ञान व आंतरिक अनुशासन के गुरु",
                        "ज्ञान",
                        "स्वामी श्री युक्तेश्वर गिरि गहरा शास्त्रज्ञान, ज्योतिष समझ और कठोर आंतरिक अनुशासन रखने वाले महान गुरु थे। उन्होंने परमहंस योगानंद जी का मार्गदर्शन किया।\n\n"
                                + "उनकी शिक्षाएँ आत्म-संयम, विवेक और आंतरिक प्रकाश की खोज पर केंद्रित हैं।"
                );
            }
        });

        findViewById(R.id.cardYogananda).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(
                        "परमहंस योगानंद",
                        "आत्म-साक्षात्कार व क्रिया योग संदेशवाहक",
                        "योग",
                        "परमहंस योगानंद जी ने भारत की प्राचीन योग और ध्यान परंपरा को विश्व पटल पर पहुँचाया। उनकी पुस्तक 'योगी कथामृत' (Autobiography of a Yogi) लाखों साधकों के लिए प्रेरणा स्रोत है।\n\n"
                                + "उन्होंने सिखाया कि नियमित ध्यान और ईश्वर के प्रति प्रेमपूर्ण स्मरण से मन में शांति और स्पष्टता आती है।"
                );
            }
        });

        findViewById(R.id.cardDhayan).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(
                        "ध्यान साधना",
                        "आंतरिक शांति व एकाग्रता",
                        "ध्यान",
                        "शांत आसन में सीधे बैठकर, शरीर को शिथिल करें और श्वास की स्वाभाविक गति पर ध्यान दें।\n\n"
                                + "भौहों के मध्य (कूटस्थ/आज्ञा केंद्र) शांत भाव से दृष्टा बनकर बैठने से विचारों की चंचलता धीरे-धीरे कम होती है।"
                );
            }
        });

        findViewById(R.id.cardDailySadhana).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(
                        "दैनिक साधना",
                        "नियमित अभ्यास क्रम",
                        "साधना",
                        "1. प्रातः और संध्या नियमित समय पर शांत स्थान चुनें।\n"
                                + "2. कुछ क्षण शरीर को ढीला छोड़ें और गहरे, शांत श्वास लें।\n"
                                + "3. गुरु और ईश्वर के प्रति कृतज्ञता का भाव रखें।\n"
                                + "4. ध्यान के बाद शांत मन से अपने दिन के कार्यों में प्रवेश करें।"
                );
            }
        });

        findViewById(R.id.cardGeetaShlok).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(
                        "आज का गीता श्लोक",
                        "श्रीमद्भगवद्गीता — अध्याय 6, श्लोक 5",
                        "गीता",
                        "उद्धरेदात्मनात्मानं नात्मानमवसादयेत् ।\n"
                                + "आत्मैव ह्यात्मनो बन्धुरात्मैव रिपुरात्मनः ॥\n\n"
                                + "व्याख्या:\n"
                                + "मनुष्य को स्वयं अपने द्वारा अपना उद्धार करना चाहिए, अपना पतन नहीं करना चाहिए; क्योंकि यह मनुष्य स्वयं ही अपना मित्र है और स्वयं ही अपना शत्रु है।"
                );
            }
        });
    }

    private void openDetail(String title, String subtitle, String badge, String body) {
        Intent intent = new Intent(MainActivity.this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_TITLE, title);
        intent.putExtra(DetailActivity.EXTRA_SUBTITLE, subtitle);
        intent.putExtra(DetailActivity.EXTRA_BADGE, badge);
        intent.putExtra(DetailActivity.EXTRA_BODY, body);
        startActivity(intent);
    }
}
