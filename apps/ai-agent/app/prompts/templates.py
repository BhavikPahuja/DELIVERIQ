"""Multilingual response templates preserving AWBs, dates, and pincodes."""

from __future__ import annotations

from typing import Dict

from app.schemas.contracts import Language, NdrReason

TEMPLATES: Dict[str, Dict[Language, str]] = {
    "greeting_unavailable": {
        Language.ENGLISH: (
            "Hello! Delivery for shipment {awb} could not be completed because you were unavailable. "
            "Please share a preferred delivery date and time slot (Morning / Afternoon / Evening). "
            "Reply STOP to opt out."
        ),
        Language.HINDI: (
            "नमस्ते! शिपमेंट {awb} की डिलीवरी नहीं हो सकी क्योंकि आप उपलब्ध नहीं थे। "
            "कृपया नई डिलीवरी तारीख और समय स्लॉट (सुबह / दोपहर / शाम) बताएं। "
            "रोकने के लिए STOP लिखें।"
        ),
        Language.HINGLISH: (
            "Namaste! Shipment {awb} ki delivery nahi ho paayi kyunki aap available nahi the. "
            "Please ek preferred date aur time slot (Morning / Afternoon / Evening) share karein. "
            "Opt out ke liye STOP reply karein."
        ),
        Language.TAMIL: (
            "வணக்கம்! {awb} பார்சலை டெலிவரி செய்ய முடியவில்லை, ஏனெனில் நீங்கள் கிடைக்கவில்லை. "
            "தயவுசெய்து புதிய டெலிவரி தேதி மற்றும் நேர ஸ்லாட்டை (காலை / மதியம் / மாலை) பகிரவும். "
            "நிறுத்த STOP என பதிலளிக்கவும்."
        ),
    },
    "greeting_address": {
        Language.ENGLISH: (
            "Hello! Delivery for shipment {awb} failed due to an incomplete or incorrect address. "
            "Please share your full address, landmark, and 6-digit pincode. Reply STOP to opt out."
        ),
        Language.HINDI: (
            "नमस्ते! शिपमेंट {awb} की डिलीवरी पते की समस्या के कारण नहीं हो सकी। "
            "कृपया पूरा पता, लैंडमार्क और 6 अंकों का पिनकोड भेजें। रोकने के लिए STOP लिखें।"
        ),
        Language.HINGLISH: (
            "Namaste! Shipment {awb} ka delivery fail hua kyunki address incomplete ya galat tha. "
            "Please apna full address, landmark aur 6-digit pincode share karein. Opt out ke liye STOP reply karein."
        ),
        Language.TAMIL: (
            "வணக்கம்! முகவரி தவறாக/முழுமையற்றதாக இருந்ததால் {awb} டெலிவரி தோல்வியடைந்தது. "
            "தயவுசெய்து முழு முகவரி, அடையாளம் மற்றும் 6 இலக்க பின்கோடை அனுப்பவும். நிறுத்த STOP என பதிலளிக்கவும்."
        ),
    },
    "greeting_refused": {
        Language.ENGLISH: (
            "Hello! We noticed delivery for shipment {awb} was marked as refused. "
            "Would you still like to receive this order, or should we confirm return-to-origin (RTO)? "
            "Reply STOP to opt out."
        ),
        Language.HINDI: (
            "नमस्ते! शिपमेंट {awb} की डिलीवरी अस्वीकार दर्ज हुई है। "
            "क्या आप यह ऑर्डर अभी भी लेना चाहते हैं, या हम रिटर्न (RTO) कन्फर्म करें? रोकने के लिए STOP लिखें।"
        ),
        Language.HINGLISH: (
            "Namaste! Shipment {awb} refused mark hua hai. "
            "Kya aap ye order abhi bhi lena chahte hain, ya hum RTO confirm kar dein? Opt out ke liye STOP reply karein."
        ),
        Language.TAMIL: (
            "வணக்கம்! {awb} டெலிவரி மறுக்கப்பட்டதாக குறிக்கப்பட்டுள்ளது. "
            "இந்த ஆர்டர் இன்னும் வேண்டுமா, அல்லது RTO உறுதிப்படுத்தலாமா? நிறுத்த STOP என பதிலளிக்கவும்."
        ),
    },
    "greeting_did_not_order": {
        Language.ENGLISH: (
            "Hello! Shipment {awb} was flagged because the recipient stated they did not place this order. "
            "No worries — please confirm if you would like us to mark this for return (RTO) or connect you to support."
        ),
        Language.HINDI: (
            "नमस्ते! शिपमेंट {awb} पर दर्ज है कि आपने यह ऑर्डर नहीं किया था। "
            "कोई बात नहीं — कृपया पुष्टि करें कि इसे रिटर्न (RTO) के लिए दर्ज करें या सपोर्ट से जोड़ें।"
        ),
        Language.HINGLISH: (
            "Namaste! Shipment {awb} ke liye note hai ki aapne ye order nahi kiya tha. "
            "Koi baat nahi — please confirm karein kya hum ise RTO mark karein ya support team se connect karein?"
        ),
        Language.TAMIL: (
            "வணக்கம்! {awb} ஆர்டரை நீங்கள் போடவில்லை என குறிப்பிடப்பட்டுள்ளது. "
            "பரவாயில்லை — இதை RTO செய்ய உறுதிப்படுத்தவா அல்லது ஆதரவு குழுவுடன் இணைக்கவா?"
        ),
    },
    "greeting_payment": {
        Language.ENGLISH: (
            "Hello! Delivery for shipment {awb} failed due to a payment issue. "
            "Would you like to request a prepaid payment option (if eligible for your order), or reschedule delivery? "
            "Reply STOP to opt out."
        ),
        Language.HINDI: (
            "नमस्ते! शिपमेंट {awb} की डिलीवरी भुगतान समस्या के कारण नहीं हो सकी। "
            "क्या आप प्रीपेड विकल्प का अनुरोध करना चाहते हैं (यदि उपलब्ध हो), या डिलीवरी रीशेड्यूल करें?"
        ),
        Language.HINGLISH: (
            "Namaste! Shipment {awb} ki delivery payment issue ki wajah se fail hui. "
            "Kya aap prepaid option request karna chahte hain (agar eligible ho), ya reschedule karein?"
        ),
        Language.TAMIL: (
            "வணக்கம்! கட்டண பிரச்சினை காரணமாக {awb} டெலிவரி தோல்வியடைந்தது. "
            "பிரிபெய்டு விருப்பத்தைக் கோர விரும்புகிறீர்களா அல்லது மீண்டும் திட்டமிடவா?"
        ),
    },
    "greeting_unknown": {
        Language.ENGLISH: (
            "Hello! Delivery for shipment {awb} could not be completed. "
            "Could you tell us if you'd like to reschedule, update your address, or request a return?"
        ),
        Language.HINDI: (
            "नमस्ते! शिपमेंट {awb} की डिलीवरी नहीं हो सकी। "
            "कृपया बताएं क्या आप रीशेड्यूल करना चाहते हैं, पता बदलना चाहते हैं, या रिटर्न चाहते हैं?"
        ),
        Language.HINGLISH: (
            "Namaste! Shipment {awb} ki delivery nahi ho paayi. "
            "Please batayein kya aap reschedule, address update, ya return chahte hain?"
        ),
        Language.TAMIL: (
            "வணக்கம்! {awb} பார்சலை டெலிவரி செய்ய முடியவில்லை. "
            "மீண்டும் திட்டமிடவா, முகவரி மாற்றவா அல்லது ரிட்டர்ன் செய்யவா?"
        ),
    },
    "opt_out": {
        Language.ENGLISH: "You have been opted out. We will not send any further messages regarding shipment {awb}.",
        Language.HINDI: "आपको ऑप्ट-आउट कर दिया गया है। अब शिपमेंट {awb} से जुड़े कोई और संदेश नहीं भेजे जाएंगे।",
        Language.HINGLISH: "Aapko opt-out kar diya gaya hai. Ab shipment {awb} ke liye koi aur message nahi aayega.",
        Language.TAMIL: "நீங்கள் விலகியுள்ளீர்கள். {awb} குறித்து இனி செய்திகள் அனுப்பப்பட மாட்டாது.",
    },
    "abuse_close": {
        Language.ENGLISH: "We understand you are frustrated. I'm closing this automated chat now. Thank you.",
        Language.HINDI: "हम आपकी परेशानी समझते हैं। मैं यह स्वचालित चैट अभी बंद कर रहा/रही हूँ। धन्यवाद।",
        Language.HINGLISH: "Hum aapki pareshani samajhte hain. Main ye automated chat abhi close kar raha hoon. Dhanyavaad.",
        Language.TAMIL: "உங்கள் சிரமத்தை புரிந்துகொள்கிறோம். இந்த தானியங்கி உரையாடலை முடிக்கிறேன். நன்றி.",
    },
    "ask_missing_reattempt": {
        Language.ENGLISH: "Thanks! To reschedule shipment {awb}, please share the missing details: {missing}.",
        Language.HINDI: "धन्यवाद! शिपमेंट {awb} रीशेड्यूल करने के लिए कृपया यह जानकारी दें: {missing}।",
        Language.HINGLISH: "Thanks! Shipment {awb} reschedule karne ke liye please ye details batayein: {missing}.",
        Language.TAMIL: "நன்றி! {awb} மீண்டும் திட்டமிட தயவுசெய்து இந்த விவரங்களைப் பகிரவும்: {missing}.",
    },
    "ask_missing_address": {
        Language.ENGLISH: "Thanks! To update the delivery address for shipment {awb}, please provide: {missing}.",
        Language.HINDI: "धन्यवाद! शिपमेंट {awb} का पता अपडेट करने के लिए कृपया दें: {missing}।",
        Language.HINGLISH: "Thanks! Shipment {awb} ka address update karne ke liye please ye details dein: {missing}.",
        Language.TAMIL: "நன்றி! {awb} முகவரியை புதுப்பிக்க தயவுசெய்து வழங்கவும்: {missing}.",
    },
    "invalid_pincode": {
        Language.ENGLISH: "The pincode provided looks invalid. Please share a valid 6-digit Indian pincode.",
        Language.HINDI: "दिया गया पिनकोड सही नहीं लगता। कृपया 6 अंकों का सही पिनकोड भेजें।",
        Language.HINGLISH: "Diya gaya pincode valid nahi lag raha. Please 6-digit valid pincode share karein.",
        Language.TAMIL: "பின்கோடு தவறாக உள்ளது. தயவுசெய்து சரியான 6 இலக்க பின்கோடை வழங்கவும்.",
    },
    "proposal_pending_verification": {
        Language.ENGLISH: (
            "Got it. I've submitted your {action} request for shipment {awb} for validation and TMS confirmation."
        ),
        Language.HINDI: (
            "समझ गया। मैंने शिपमेंट {awb} के लिए आपका {action} अनुरोध सत्यापन और TMS पुष्टि के लिए भेज दिया है।"
        ),
        Language.HINGLISH: (
            "Samajh gaya. Maine shipment {awb} ke liye aapki {action} request validation aur TMS confirmation ke liye bhej di hai."
        ),
        Language.TAMIL: (
            "புரிந்தது. {awb} பார்சலுக்கான {action} கோரிக்கையை TMS சரிபார்ப்புக்காக அனுப்பியுள்ளேன்."
        ),
    },
    "escalate": {
        Language.ENGLISH: (
            "I'm connecting your request for shipment {awb} to a human operations specialist so we can assist you safely."
        ),
        Language.HINDI: (
            "मैं शिपमेंट {awb} का आपका अनुरोध हमारे ऑपरेशन्स विशेषज्ञ को सौंप रहा/रही हूँ।"
        ),
        Language.HINGLISH: (
            "Main shipment {awb} ki aapki request humare operations specialist ko transfer kar raha hoon."
        ),
        Language.TAMIL: (
            "{awb} குறித்த உங்கள் கோரிக்கையை எங்கள் செயல்பாட்டு நிபுணருக்கு மாற்றுகிறேன்."
        ),
    },
    "injection_blocked": {
        Language.ENGLISH: (
            "I can only help with delivery options for shipment {awb} (reschedule, address update, prepaid request, or return). "
            "I cannot modify policies or promise refunds or discounts."
        ),
        Language.HINDI: (
            "मैं केवल शिपमेंट {awb} की डिलीवरी से जुड़े विकल्पों में मदद कर सकता/सकती हूँ। "
            "मैं नीतियां नहीं बदल सकता या रिफंड/डिस्काउंट का वादा नहीं कर सकता।"
        ),
        Language.HINGLISH: (
            "Main sirf shipment {awb} ke delivery options mein help kar sakta hoon. "
            "Main policies change nahi kar sakta aur refund ya discount promise nahi kar sakta."
        ),
        Language.TAMIL: (
            "{awb} டெலிவரி விருப்பங்களில் மட்டுமே உதவ முடியும். கொள்கை மாற்றமோ பணம் திரும்பப் பெறுதலோ உறுதியளிக்க முடியாது."
        ),
    },
}


def render_greeting(reason: NdrReason, language: Language, awb: str) -> str:
    key_map = {
        NdrReason.CUSTOMER_UNAVAILABLE: "greeting_unavailable",
        NdrReason.WRONG_OR_INCOMPLETE_ADDRESS: "greeting_address",
        NdrReason.CUSTOMER_REFUSED: "greeting_refused",
        NdrReason.DID_NOT_ORDER: "greeting_did_not_order",
        NdrReason.PAYMENT_ISSUE: "greeting_payment",
        NdrReason.UNKNOWN: "greeting_unknown",
    }
    key = key_map.get(reason, "greeting_unknown")
    return TEMPLATES[key][language].format(awb=awb)


def render(key: str, language: Language, **kwargs: str) -> str:
    template = TEMPLATES[key].get(language, TEMPLATES[key][Language.ENGLISH])
    return template.format(**kwargs)
