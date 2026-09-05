/* =========================================
   ÉLÉMENTS HTML
========================================= */

const birthDateInput =
    document.getElementById("birthDate");

const birthTimeInput =
    document.getElementById("birthTime");

const saveBirthButton =
    document.getElementById("saveBirth");

const settingsButton =
    document.getElementById("settingsButton");

const settingsOverlay =
    document.getElementById("settingsOverlay");

const closeSettings =
    document.getElementById("closeSettings");

const themeSelect =
    document.getElementById("theme");

const accentColor =
    document.getElementById("accentColor");

const paypalButton =
    document.getElementById("paypalButton");

const rewardedButton =
    document.getElementById("rewardedButton");

const rewardMessage =
    document.getElementById("rewardMessage");


/* =========================================
   COMPTE À REBOURS
========================================= */

const daysElement =
    document.getElementById("days");

const hoursElement =
    document.getElementById("hours");

const minutesElement =
    document.getElementById("minutes");

const secondsElement =
    document.getElementById("seconds");


/* =========================================
   TEMPS VÉCU
========================================= */

const lifeYears =
    document.getElementById("lifeYears");

const lifeMonths =
    document.getElementById("lifeMonths");

const lifeDays =
    document.getElementById("lifeDays");

const lifeHours =
    document.getElementById("lifeHours");

const lifeMinutes =
    document.getElementById("lifeMinutes");

const lifeSeconds =
    document.getElementById("lifeSeconds");


/* =========================================
   AUTRES ÉLÉMENTS
========================================= */

const progressBar =
    document.getElementById("progressBar");

const progressText =
    document.getElementById("progressText");

const adultMessage =
    document.getElementById("adultMessage");

const countdownContainer =
    document.getElementById("countdownContainer");


/* =========================================
   RÉGLAGES POP-UP
========================================= */

settingsButton.addEventListener(
    "click",
    () => {

        settingsOverlay.classList.add("open");

    }
);


closeSettings.addEventListener(
    "click",
    () => {

        settingsOverlay.classList.remove("open");

    }
);


/* Fermer en cliquant sur l'arrière-plan */

settingsOverlay.addEventListener(
    "click",
    (event) => {

        if (
            event.target === settingsOverlay
        ) {

            settingsOverlay.classList.remove(
                "open"
            );

        }

    }
);


/* =========================================
   DATE DE NAISSANCE
========================================= */

function getBirthDate() {

    const date =
        birthDateInput.value;

    const time =
        birthTimeInput.value || "00:00";

    if (!date) {
        return null;
    }

    return new Date(
        `${date}T${time}:00`
    );
}


/* =========================================
   SAUVEGARDE
========================================= */

saveBirthButton.addEventListener(
    "click",
    () => {

        if (!birthDateInput.value) {

            alert(
                "Choisis d'abord ta date de naissance."
            );

            return;
        }

        localStorage.setItem(
            "birthDate",
            birthDateInput.value
        );

        localStorage.setItem(
            "birthTime",
            birthTimeInput.value || "00:00"
        );

        updateAll();

        settingsOverlay.classList.remove(
            "open"
        );
    }
);


/* =========================================
   CHARGEMENT DES RÉGLAGES
========================================= */

function loadSettings() {

    const savedDate =
        localStorage.getItem("birthDate");

    const savedTime =
        localStorage.getItem("birthTime");

    const savedTheme =
        localStorage.getItem("theme");

    const savedAccent =
        localStorage.getItem("accentColor");


    if (savedDate) {

        birthDateInput.value =
            savedDate;
    }


    if (savedTime) {

        birthTimeInput.value =
            savedTime;
    }


    if (savedTheme) {

        themeSelect.value =
            savedTheme;

    } else {

        themeSelect.value =
            "system";
    }


    if (savedAccent) {

        accentColor.value =
            savedAccent;

        document.documentElement.style
            .setProperty(
                "--accent",
                savedAccent
            );
    }

    applyTheme();
}


/* =========================================
   THÈME
========================================= */

themeSelect.addEventListener(
    "change",
    () => {

        localStorage.setItem(
            "theme",
            themeSelect.value
        );

        applyTheme();
    }
);


function applyTheme() {

    const theme =
        themeSelect.value;


    document.body.classList.remove(
        "light",
        "dark"
    );


    if (theme === "dark") {

        document.body.classList.add(
            "dark"
        );

        return;
    }


    if (theme === "light") {

        document.body.classList.add(
            "light"
        );

        return;
    }


    /* Mode système */

    if (
        window.matchMedia(
            "(prefers-color-scheme: dark)"
        ).matches
    ) {

        document.body.classList.add(
            "dark"
        );

    } else {

        document.body.classList.add(
            "light"
        );
    }
}


/* =========================================
   COULEUR
========================================= */

accentColor.addEventListener(
    "input",
    () => {

        const color =
            accentColor.value;

        document.documentElement.style
            .setProperty(
                "--accent",
                color
            );

        localStorage.setItem(
            "accentColor",
            color
        );
    }
);


/* =========================================
   CALCUL DU 18e ANNIVERSAIRE
========================================= */

function get18Birthday(birthDate) {

    const birthday =
        new Date(birthDate);

    birthday.setFullYear(
        birthday.getFullYear() + 18
    );

    return birthday;
}


/* =========================================
   FORMATAGE
========================================= */

function pad(number) {

    return String(number)
        .padStart(2, "0");
}


/* =========================================
   COMPTE À REBOURS
========================================= */

function updateCountdown() {

    const birthDate =
        getBirthDate();


    if (!birthDate) {

        daysElement.textContent = "0";
        hoursElement.textContent = "0";
        minutesElement.textContent = "0";
        secondsElement.textContent = "0";

        progressBar.style.width = "0%";

        progressText.textContent =
            "Définis ta date de naissance";

        adultMessage.classList.add(
            "hidden"
        );

        return;
    }


    const now =
        new Date();

    const eighteenthBirthday =
        get18Birthday(birthDate);


    const remaining =
        eighteenthBirthday - now;


    /* ================================
       18 ANS DÉJÀ ATTEINTS
    ================================= */

    if (remaining <= 0) {

        daysElement.textContent = "0";
        hoursElement.textContent = "0";
        minutesElement.textContent = "0";
        secondsElement.textContent = "0";

        progressBar.style.width =
            "100%";

        progressText.textContent =
            "100 %";

        adultMessage.classList.remove(
            "hidden"
        );

        countdownContainer.classList.add(
            "hidden"
        );

        return;
    }


    countdownContainer.classList.remove(
        "hidden"
    );

    adultMessage.classList.add(
        "hidden"
    );


    /* ================================
       CALCUL
    ================================= */

    const totalSeconds =
        Math.floor(
            remaining / 1000
        );


    const days =
        Math.floor(
            totalSeconds / 86400
        );


    const hours =
        Math.floor(
            (totalSeconds % 86400) / 3600
        );


    const minutes =
        Math.floor(
            (totalSeconds % 3600) / 60
        );


    const seconds =
        totalSeconds % 60;


    daysElement.textContent =
        days;

    hoursElement.textContent =
        pad(hours);

    minutesElement.textContent =
        pad(minutes);

    secondsElement.textContent =
        pad(seconds);


    /* ================================
       PROGRESSION
    ================================= */

    const totalDuration =
        eighteenthBirthday -
        birthDate;


    const elapsed =
        now -
        birthDate;


    let percentage =
        (elapsed / totalDuration) * 100;


    percentage =
        Math.max(
            0,
            Math.min(
                100,
                percentage
            )
        );


    progressBar.style.width =
        percentage + "%";


    progressText.textContent =
        percentage.toFixed(8) + " %";
}


/* =========================================
   TEMPS VÉCU
========================================= */

function updateLifetime() {

    const birthDate =
        getBirthDate();


    if (!birthDate) {

        lifeYears.textContent = "0";
        lifeMonths.textContent = "0";
        lifeDays.textContent = "0";
        lifeHours.textContent = "0";
        lifeMinutes.textContent = "0";
        lifeSeconds.textContent = "0";

        return;
    }


    const now =
        new Date();


    if (birthDate > now) {

        return;
    }


    /* =====================================
       ANNÉES / MOIS / JOURS
    ====================================== */

    let years =
        now.getFullYear() -
        birthDate.getFullYear();


    let months =
        now.getMonth() -
        birthDate.getMonth();


    let days =
        now.getDate() -
        birthDate.getDate();


    if (days < 0) {

        months--;

        const previousMonth =
            new Date(
                now.getFullYear(),
                now.getMonth(),
                0
            );

        days +=
            previousMonth.getDate();
    }


    if (months < 0) {

        years--;

        months += 12;
    }


    /* =====================================
       HEURES / MINUTES / SECONDES
    ====================================== */

    let hours =
        now.getHours() -
        birthDate.getHours();


    let minutes =
        now.getMinutes() -
        birthDate.getMinutes();


    let seconds =
        now.getSeconds() -
        birthDate.getSeconds();


    if (seconds < 0) {

        seconds += 60;

        minutes--;
    }


    if (minutes < 0) {

        minutes += 60;

        hours--;
    }


    if (hours < 0) {

        hours += 24;

        days--;
    }


    if (days < 0) {

        months--;

        const previousMonth =
            new Date(
                now.getFullYear(),
                now.getMonth(),
                0
            );

        days +=
            previousMonth.getDate();

    }


    if (months < 0) {

        months += 12;

        years--;
    }


    lifeYears.textContent =
        years;

    lifeMonths.textContent =
        months;

    lifeDays.textContent =
        days;

    lifeHours.textContent =
        pad(hours);

    lifeMinutes.textContent =
        pad(minutes);

    lifeSeconds.textContent =
        pad(seconds);
}


/* =========================================
   MISE À JOUR
========================================= */

function updateAll() {

    updateCountdown();

    updateLifetime();
}


setInterval(
    updateAll,
    1000
);


/* =========================================
   PAYPAL
========================================= */

paypalButton.addEventListener(
    "click",
    () => {

        if (
            window.Android &&
            typeof window.Android.openPayPal ===
            "function"
        ) {

            window.Android.openPayPal();

        } else {

            alert(
                "Le lien PayPal sera disponible dans la version Android."
            );
        }
    }
);


/* =========================================
   PUBLICITÉ RÉCOMPENSÉE
========================================= */

rewardedButton.addEventListener(
    "click",
    () => {

        rewardMessage.textContent =
            "Chargement de la publicité...";


        if (
            window.Android &&
            typeof window.Android.showRewardedAd ===
            "function"
        ) {

            window.Android.showRewardedAd();

        } else {

            rewardMessage.textContent =
                "La publicité récompensée est disponible dans l'application Android.";
        }
    }
);


/* =========================================
   CALLBACK APRÈS PUBLICITÉ
========================================= */

window.rewardCompleted =
    function () {

        rewardMessage.textContent =
            "❤️ Merci pour ton soutien !";

    };


/* =========================================
   PUBLICITÉ PAS ENCORE PRÊTE
========================================= */

window.rewardedAdNotReady =
    function () {

        rewardMessage.textContent =
            "La publicité n'est pas encore prête. Réessaie dans quelques secondes.";

    };


/* =========================================
   INITIALISATION
========================================= */

loadSettings();

updateAll();