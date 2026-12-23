"use strict";
const $ = id => document.getElementById(id);
const dateInput = $("birthDate");
const hourInput = $("birthHour");
const minuteInput = $("birthMinute");

try {
  const saved = JSON.parse(localStorage.getItem("versMes18Ans.birth") || "null");
  if (saved && saved.date) {
    dateInput.value = saved.date;
    hourInput.value = saved.hour ?? 12;
    minuteInput.value = saved.minute ?? 0;
  }
} catch (_) {}

function getBirth() {
  if (!dateInput.value) return null;
  const [year, month, day] = dateInput.value.split("-").map(Number);
  const hour = Math.max(0, Math.min(23, Number(hourInput.value) || 0));
  const minute = Math.max(0, Math.min(59, Number(minuteInput.value) || 0));
  return new Date(year, month - 1, day, hour, minute, 0, 0);
}
function duration(ms) {
  const seconds = Math.max(0, Math.floor(ms / 1000));
  return {
    days: Math.floor(seconds / 86400),
    hours: Math.floor(seconds % 86400 / 3600),
    minutes: Math.floor(seconds % 3600 / 60),
    seconds: seconds % 60
  };
}
function update() {
  const birth = getBirth();
  const now = new Date();
  if (!birth || Number.isNaN(birth.getTime()) || birth > now) {
    $("status").textContent = "Saisis une date de naissance valide dans le passé.";
    $("livedTime").textContent = "En attente d’une date valide.";
    return;
  }
  const eighteenth = new Date(birth);
  eighteenth.setFullYear(eighteenth.getFullYear() + 18);
  const remaining = eighteenth - now;
  const livedMs = now - birth;

  if (remaining > 0) {
    const t = duration(remaining);
    $("countdownTitle").textContent = "Avant tes 18 ans";
    $("status").textContent = "Le compte à rebours est en cours.";
    $("days").textContent = t.days.toLocaleString("fr-FR");
    $("hours").textContent = String(t.hours).padStart(2, "0");
    $("minutes").textContent = String(t.minutes).padStart(2, "0");
    $("seconds").textContent = String(t.seconds).padStart(2, "0");
  } else {
    $("countdownTitle").textContent = "Tu as 18 ans ou plus 🎉";
    $("status").textContent = "Le compte à rebours est terminé.";
    ["days", "hours", "minutes", "seconds"].forEach(id => $(id).textContent = "0");
  }

  const progress = Math.max(0, Math.min(100, livedMs / (eighteenth - birth) * 100));
  $("progressBar").style.width = progress + "%";
  $("progressText").textContent = progress.toFixed(2).replace(".", ",") + " %";

  let years = now.getFullYear() - birth.getFullYear();
  const anniversary = new Date(birth);
  anniversary.setFullYear(birth.getFullYear() + years);
  if (anniversary > now) years--;
  const yearDate = new Date(birth);
  yearDate.setFullYear(birth.getFullYear() + years);
  let cursor = new Date(yearDate);
  let months = 0;
  while (months < 11) {
    const next = new Date(cursor);
    next.setMonth(next.getMonth() + 1);
    if (next > now) break;
    cursor = next;
    months++;
  }
  const rest = duration(now - cursor);
  $("livedTime").textContent =
    `${years} an(s), ${months} mois, ${rest.days} jour(s), ` +
    `${rest.hours} h ${rest.minutes} min ${rest.seconds} s`;
}
// Notifications aux étapes importantes du compte à rebours (suggestion d'un testeur).
// La page calcule les dates des jalons, l'application Android programme les notifications.
function scheduleMilestones() {
  if (!window.Android || typeof window.Android.scheduleMilestones !== "function") return;
  const birth = getBirth();
  if (!birth || Number.isNaN(birth.getTime()) || birth > new Date()) return;
  const eighteenth = new Date(birth);
  eighteenth.setFullYear(eighteenth.getFullYear() + 18);
  const now = new Date();
  const at = (years, months, days) => {
    const d = new Date(eighteenth);
    d.setFullYear(d.getFullYear() - years);
    d.setMonth(d.getMonth() - months);
    d.setDate(d.getDate() - days);
    return d;
  };
  const milestones = [
    { date: at(1, 0, 0), title: "Plus qu'un an ! 🎂", text: "Dans un an jour pour jour, tu auras 18 ans." },
    { date: at(0, 6, 0), title: "Plus que 6 mois ! ⏳", text: "La moitié de ta dernière année avant tes 18 ans est passée." },
    { date: at(0, 0, 100), title: "Plus que 100 jours ! 🔢", text: "Le compte à rebours entre dans ses 100 derniers jours." },
    { date: at(0, 0, 30), title: "Plus que 30 jours ! 📅", text: "Un mois avant tes 18 ans." },
    { date: at(0, 0, 7), title: "Plus qu'une semaine ! 🎉", text: "Dans 7 jours, tu auras 18 ans." },
    { date: at(0, 0, 1), title: "Demain, tu as 18 ans ! 🎈", text: "Plus qu'un jour avant tes 18 ans." },
    { date: eighteenth, title: "Joyeux anniversaire, tu as 18 ans ! 🎂🎉", text: "Le compte à rebours est terminé. Bienvenue dans l'âge adulte !" }
  ]
    .filter(m => m.date > now)
    .map(m => ({ at: m.date.getTime(), title: m.title, text: m.text }));
  window.Android.scheduleMilestones(JSON.stringify(milestones));
}
$("saveBirth").addEventListener("click", () => {
  const birth = getBirth();
  if (!birth || Number.isNaN(birth.getTime()) || birth > new Date()) {
    $("status").textContent = "Vérifie la date et l’heure de naissance.";
    return;
  }
  localStorage.setItem("versMes18Ans.birth", JSON.stringify({
    date: dateInput.value,
    hour: Number(hourInput.value) || 0,
    minute: Number(minuteInput.value) || 0
  }));
  update();
  scheduleMilestones();
  $("status").textContent = "Informations enregistrées.";
});
$("paypalButton").addEventListener("click", () => {
  const url = "https://paypal.me/lefilou20yt?country.x=FR&locale.x=fr_FR";
  if (window.Android && typeof window.Android.openPayPal === "function") {
    window.Android.openPayPal();
  } else {
    window.open(url, "_blank", "noopener");
  }
});
$("rewardedButton").addEventListener("click", () => {
  $("rewardMessage").textContent = "";
  if (window.Android && typeof window.Android.showRewardedAd === "function") {
    window.Android.showRewardedAd();
  } else {
    $("rewardMessage").textContent = "La publicité récompensée fonctionne dans l’application Android.";
  }
});
window.onRewardedAdCompleted = () => {
  $("rewardMessage").textContent = "Merci pour ton soutien !";
};
update();
scheduleMilestones();
setInterval(update, 1000);
