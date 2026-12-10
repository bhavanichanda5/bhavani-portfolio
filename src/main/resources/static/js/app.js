(() => {
  const $ = (s) => document.querySelector(s);
  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const chips = (a) => a.map((t) => `<span class="chip">${esc(t)}</span>`).join("");

  // theme
  const root = document.documentElement;
  try { const t = localStorage.getItem("theme"); if (t) root.dataset.theme = t; } catch (e) {}
  $("#theme").onclick = () => {
    root.dataset.theme = root.dataset.theme === "dark" ? "light" : "dark";
    try { localStorage.setItem("theme", root.dataset.theme); } catch (e) {}
  };
  $("#burger").onclick = () => $("#menu").classList.toggle("open");
  $("#menu").onclick = () => $("#menu").classList.remove("open");

  function render(d) {
    document.title = `${d.name} | ${d.title}`;
    $("#h-name").textContent = d.name;
    $("#h-title").textContent = d.title;
    $("#h-tag").textContent = d.tagline;
    $("#b-resume").href = d.links.resume;
    $("#about-text").textContent = d.summary;
    $("#loc").textContent = "📍 " + d.location;
    $("#foot").textContent = `© ${new Date().getFullYear()} ${d.name}. Built with Java & Spring Boot.`;

    const social = [["GitHub", d.links.github], ["LinkedIn", d.links.linkedin], ["LeetCode", d.links.leetcode]];
    $("#socials").innerHTML = social.map(([n, u]) => `<a href="${esc(u)}" target="_blank" rel="noopener">${n} ↗</a>`).join("");

    $("#stats").innerHTML = d.stats.map((s) => `<div><strong>${esc(s.value)}</strong><span>${esc(s.label)}</span></div>`).join("");

    $("#skills-grid").innerHTML = d.skills.map((g) => `<div class="card"><h4>${esc(g.group)}</h4><div class="chips">${chips(g.items)}</div></div>`).join("");

    $("#exp").innerHTML = d.experience.map((e) => `
      <article class="tl-item card">
        <div class="tl-head"><div><h4>${esc(e.role)}</h4><p class="muted">${esc(e.company)}</p></div><span class="mono period">${esc(e.period)}</span></div>
        <ul>${e.points.map((p) => `<li>${esc(p)}</li>`).join("")}</ul>
        <div class="chips">${chips(e.tech)}</div>
      </article>`).join("");

    $("#proj").innerHTML = d.projects.map((p) => `
      <article class="card proj">
        <span class="badge mono">${esc(p.badge)}</span>
        <h4>${esc(p.title)}</h4>
        <p class="muted">${esc(p.description)}</p>
        ${p.problem ? `
        <div class="tabs" role="tablist">
          <button class="tab on" role="tab" aria-selected="true" data-tab="problem">Problem</button>
          <button class="tab" role="tab" aria-selected="false" data-tab="solution">Solution</button>
        </div>
        <div class="tab-panel" data-panel="problem"><p class="muted">${esc(p.problem)}</p></div>
        <div class="tab-panel" data-panel="solution" hidden><ul>${(p.solution || []).map((s) => `<li>${esc(s)}</li>`).join("")}</ul></div>` : ""}
        ${p.highlights && p.highlights.length ? `<ul>${p.highlights.map((h) => `<li>${esc(h)}</li>`).join("")}</ul>` : ""}
        <div class="chips">${chips(p.tech)}</div>
        <div class="proj-links">
          ${p.live ? `<a class="btn primary sm" href="${esc(p.live)}" target="_blank" rel="noopener">Live demo ↗</a>` : ""}
          ${p.github ? `<a class="btn sm" href="${esc(p.github)}" target="_blank" rel="noopener">GitHub ↗</a>` : ""}
        </div>
      </article>`).join("");

    $("#edu").innerHTML = d.education.map((e) => `
      <div class="card"><h4>${esc(e.degree)}</h4><p class="muted">${esc(e.school)}</p>
      <p class="mono period">${esc(e.period)} · ${esc(e.detail)}</p></div>`).join("");
    $("#certs").innerHTML = d.certifications.map((c) => `
      <div class="card cert"><h4>${esc(c.title)}</h4><p class="muted">${esc(c.issuer)} · ${esc(c.date)}</p></div>`).join("");

    $("#info").innerHTML = `
      <li><span>Email</span><a href="mailto:${esc(d.email)}">${esc(d.email)}</a></li>
      <li><span>Phone</span><a href="tel:${esc(d.phone.replace(/\s/g, ""))}">${esc(d.phone)}</a></li>
      <li><span>LinkedIn</span><a href="${esc(d.links.linkedin)}" target="_blank" rel="noopener">bhavani-chanda</a></li>
      <li><span>GitHub</span><a href="${esc(d.links.github)}" target="_blank" rel="noopener">bhavanichanda5</a></li>
      <li><span>LeetCode</span><a href="${esc(d.links.leetcode)}" target="_blank" rel="noopener">chbhavani</a></li>`;
    document.querySelectorAll(".proj .tabs").forEach((bar) => {
      const card = bar.closest(".proj");
      bar.addEventListener("click", (e) => {
        const b = e.target.closest(".tab");
        if (!b) return;
        bar.querySelectorAll(".tab").forEach((t) => { const on = t === b; t.classList.toggle("on", on); t.setAttribute("aria-selected", on); });
        card.querySelectorAll(".tab-panel").forEach((pn) => { pn.hidden = pn.dataset.panel !== b.dataset.tab; });
      });
    });
    window.__email = d.email;
    observe();
  }

  function observe() {
    const io = new IntersectionObserver((es) => es.forEach((e) => { if (e.isIntersecting) { e.target.classList.add("in"); io.unobserve(e.target); } }), { threshold: 0.08 });
    document.querySelectorAll(".reveal").forEach((el) => io.observe(el));
  }

  fetch("/api/portfolio").then((r) => r.json()).then(render).catch(() => { observe(); });

  // contact form
  $("#form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    const f = ev.target, st = $("#status"), btn = $("#send");
    const body = Object.fromEntries(new FormData(f));
    if (!f.checkValidity()) { st.textContent = "Please fill all fields correctly (message needs at least 10 characters)."; st.className = "status err"; return; }
    btn.disabled = true; st.className = "status"; st.textContent = "Sending...";
    try {
      const r = await fetch("/api/contact", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
      const j = await r.json().catch(() => ({}));
      st.textContent = j.message || (r.ok ? "Message sent." : "Something went wrong.");
      st.className = "status " + (r.ok ? "ok" : "err");
      if (r.ok) f.reset();
    } catch (e) {
      st.textContent = `Could not send right now. Please email me at ${window.__email || "bhavanichanda5@gmail.com"}.`;
      st.className = "status err";
    } finally { btn.disabled = false; }
  });
})();