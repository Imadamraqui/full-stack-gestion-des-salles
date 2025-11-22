import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import Swal from "sweetalert2";

const app = createApp(App);

app.config.globalProperties.$swal = Swal; // Ajoute Swal comme propriété globale
app.use(router).mount("#app");
