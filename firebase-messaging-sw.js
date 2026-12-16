importScripts("https://www.gstatic.com/firebasejs/10.14.1/firebase-app-compat.js");
importScripts("https://www.gstatic.com/firebasejs/10.14.1/firebase-messaging-compat.js");

firebase.initializeApp({
  apiKey: "AIzaSyBNqm4fKxhKUgZic0V4WKFBOrHCsbmALkI",
  authDomain: "yeshua-ride.firebaseapp.com",
  projectId: "yeshua-ride",
  storageBucket: "yeshua-ride.firebasestorage.app",
  messagingSenderId: "163083567800",
  appId: "1:163083567800:web:368f8c6b6d34aaced0ea4d"
});

const messaging = firebase.messaging();

messaging.onBackgroundMessage((payload) => {
  if (payload.notification) return;

  self.registration.showNotification(
    "🚘 Yeshua Ride",
    {
      body: "¡Tienes una nueva solicitud de viaje!",
      tag: "nuevo-viaje"
    }
  );
});
