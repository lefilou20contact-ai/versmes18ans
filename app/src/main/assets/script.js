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
setInterval(update, 1000);
