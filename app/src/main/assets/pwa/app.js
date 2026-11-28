(function () {
  'use strict';

  /* =========================================================
     1. PWA REGISTRATION, INSTALL PROMPT & OFFLINE STATUS
     ========================================================= */
  let deferredInstallPrompt = null;
  const installBtn = document.getElementById('pwaInstallBtn');
  const pwaStatusChip = document.getElementById('pwaStatusChip');
  const drawerPwaStatus = document.getElementById('drawerPwaStatus');

  function updateNetworkStatus() {
    const isStandalone = window.matchMedia('(display-mode: standalone)').matches || window.navigator.standalone;
    if (!navigator.onLine) {
      pwaStatusChip.textContent = 'PWA // OFFLINE CACHED';
      drawerPwaStatus.textContent = 'PWA MODE :: RUNNING FROM OFFLINE CACHE';
    } else if (isStandalone) {
      pwaStatusChip.textContent = 'PWA // STANDALONE';
      drawerPwaStatus.textContent = 'PWA MODE :: INSTALLED STANDALONE';
    } else {
      pwaStatusChip.textContent = 'PWA // OFFLINE READY';
      drawerPwaStatus.textContent = 'PWA READY :: OFFLINE-CAPABLE SHELL';
    }
  }

  if ('serviceWorker' in navigator && (location.protocol === 'https:' || location.hostname === 'localhost')) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('./sw.js').then(() => {
        updateNetworkStatus();
      }).catch(() => {});
    });
  }

  window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    deferredInstallPrompt = e;
    installBtn.classList.add('is-available');
  });

  installBtn.addEventListener('click', async () => {
    if (!deferredInstallPrompt) return;
    deferredInstallPrompt.prompt();
    const result = await deferredInstallPrompt.userChoice;
    if (result.outcome === 'accepted') {
      showToast('PWA :: INSTALLED TO HOME SCREEN');
    }
    deferredInstallPrompt = null;
    installBtn.classList.remove('is-available');
  });

  window.addEventListener('online', updateNetworkStatus);
  window.addEventListener('offline', updateNetworkStatus);
  updateNetworkStatus();

  /* =========================================================
     2. GLOBAL TELEMETRY & PHYSICS STATE
     ========================================================= */
  const state = {
    struckDiscs: new Set([0, 1, 2, 3, 4, 5]),
    cadence: 60,
    forceUa: 35,
    visitors: 150,
    pulseSec: 0.05,
    vRaw: 3.8,
    vDrop: 1.4,
    vNet: 2.4,
    capFarads: 100e-6,
    stepsPerVisitor: 8,

    sessionSteps: 14,
    capVoltage: 2.42,
    breachActive: false,
    traceHexCounter: 0x8F,
    activeMat: 0,
    selectedEventId: 'EVT_01_MAT_A_STEP',
    replayMs: -1,
    isReplaying: false,
    scopePulseEnergy: 0,
    cinemaPulseBoost: 0
  };

  function computePhysics() {
    const activeDiscs = Math.max(1, state.struckDiscs.size);
    const iPeakUa = activeDiscs * state.forceUa;
    const iPeakMa = iPeakUa / 1000;
    const utilPct = (iPeakUa / 1500) * 100;
    const stepsPerSec = state.cadence / 60;
    const dutyCycle = Math.min(1, stepsPerSec * state.pulseSec);
    const iAvgUa = iPeakUa * dutyCycle;
    const powerBurstMw = state.vNet * iPeakMa;
    const energyStepMj = powerBurstMw * state.pulseSec;

    const eCap33Mj = 0.5 * state.capFarads * 3.3 * 3.3 * 1000;
    const eCap50Mj = 0.5 * state.capFarads * 5.0 * 5.0 * 1000;
    const cycles33 = Math.max(1, Math.ceil(eCap33Mj / energyStepMj));
    const cycles50 = Math.max(1, Math.ceil(eCap50Mj / energyStepMj));

    const totalDailySteps = state.visitors * state.stepsPerVisitor;
    const dailyEnergyJoules = (totalDailySteps * energyStepMj) / 1000;
    const dailyChargeC = totalDailySteps * (iPeakUa * 1e-6) * state.pulseSec;
    const dailyMah = dailyChargeC / 3.6;
    const ledRuntimeSec = (dailyEnergyJoules * 1000) / 2.0;

    return {
      activeDiscs, iPeakUa, iPeakMa, utilPct, stepsPerSec, dutyCycle,
      iAvgUa, powerBurstMw, energyStepMj, cycles33, cycles50,
      dailyEnergyJoules, dailyMah, ledRuntimeSec
    };
  }

  /* =========================================================
     3. CALCULATOR + INTERACTIVE 30-DISC DUAL-MAT PAD
     ========================================================= */
  const elSliderDiscs = document.getElementById('sliderDiscs');
  const elSliderCadence = document.getElementById('sliderCadence');
  const elSliderVisitors = document.getElementById('sliderVisitors');
  const elForceBtns = document.querySelectorAll('.force-btn');
  const matAGrid = document.getElementById('matAGrid');
  const matBGrid = document.getElementById('matBGrid');
  const discButtons = [];

  for (let i = 0; i < 30; i++) {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'piezo-node-btn';
    btn.setAttribute('aria-label', `Toggle piezo disc ${i + 1}`);
    btn.addEventListener('click', () => {
      if (state.struckDiscs.has(i)) {
        if (state.struckDiscs.size > 1) state.struckDiscs.delete(i);
      } else {
        state.struckDiscs.add(i);
      }
      elSliderDiscs.value = state.struckDiscs.size;
      state.scopePulseEnergy = 1.0;
      state.cinemaPulseBoost = 0.8;
      renderCalculator();
    });
    (i < 15 ? matAGrid : matBGrid).appendChild(btn);
    discButtons.push(btn);
  }

  function updateSliderBg(slider) {
    const min = Number(slider.min);
    const max = Number(slider.max);
    const val = Number(slider.value);
    const pct = ((val - min) / (max - min)) * 100;
    slider.style.background = `linear-gradient(to right, #52a8ff 0%, #52a8ff ${pct}%, #1f1f1f ${pct}%, #1f1f1f 100%)`;
  }

  function renderCalculator() {
    const m = computePhysics();

    discButtons.forEach((b, idx) => b.classList.toggle('is-struck', state.struckDiscs.has(idx)));
    document.getElementById('discPadCount').textContent = `${m.activeDiscs}/30 ON`;
    document.getElementById('valDiscs').textContent = `${m.activeDiscs} ${m.activeDiscs === 1 ? 'disc' : 'discs'}`;
    document.getElementById('valCadence').textContent = `${state.cadence} steps/min`;
    document.getElementById('valForce').textContent = `${state.forceUa} µA / disc`;
    document.getElementById('valVisitors').textContent = `${state.visitors} visitors/day`;

    updateSliderBg(elSliderDiscs);
    updateSliderBg(elSliderCadence);
    updateSliderBg(elSliderVisitors);

    document.getElementById('outPeakUa').textContent = `${m.iPeakUa.toLocaleString()} µA`;
    document.getElementById('outPeakMa').textContent = `(${m.iPeakMa.toFixed(3)} mA)`;
    document.getElementById('outUtilPct').textContent = `${m.utilPct.toFixed(1)}%`;
    document.getElementById('outLoadBar').style.width = `${Math.max(2, m.utilPct)}%`;

    const regime = m.iPeakUa >= 1000 ? 'PEAK SURGE BURST' : m.iPeakUa >= 300 ? 'HIGH HARVEST YIELD' : 'NOMINAL HARVEST';
    document.getElementById('calcRegimeChip').textContent = regime;
    document.getElementById('outAvgCurrent').textContent = `${m.iAvgUa.toFixed(2)} µA`;
    document.getElementById('outDutyCycle').textContent = `${(m.dutyCycle * 100).toFixed(1)}% duty @ ${m.stepsPerSec.toFixed(2)} Hz`;
    document.getElementById('outStepEnergy').textContent = `${m.energyStepMj.toFixed(4)} mJ`;
    document.getElementById('outStepPower').textContent = `${m.powerBurstMw.toFixed(3)} mW burst (2.4V DC)`;
    document.getElementById('outCapCycles').textContent = `${m.cycles33} / ${m.cycles50}`;

    const ledTxt = m.ledRuntimeSec >= 60 ? `${(m.ledRuntimeSec / 60).toFixed(1)}m LED` : `${m.ledRuntimeSec.toFixed(1)}s LED`;
    document.getElementById('outDailyYield').textContent = `${m.dailyEnergyJoules.toFixed(4)} J`;
    document.getElementById('outDailyMah').textContent = `${m.dailyMah.toFixed(4)} mAh · ~${ledTxt}`;
    document.getElementById('hudLastPulse').textContent = `${m.iPeakUa} µA`;

    renderTraceInspector();
  }

  elSliderDiscs.addEventListener('input', (e) => {
    const count = Number(e.target.value);
    state.struckDiscs = new Set(Array.from({ length: count }, (_, i) => i));
    renderCalculator();
  });
  elSliderCadence.addEventListener('input', (e) => { state.cadence = Number(e.target.value); renderCalculator(); });
  elSliderVisitors.addEventListener('input', (e) => { state.visitors = Number(e.target.value); renderCalculator(); });

  elForceBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      elForceBtns.forEach((b) => b.classList.remove('is-active'));
      btn.classList.add('is-active');
      state.forceUa = Number(btn.dataset.force);
      state.scopePulseEnergy = 1.0;
      renderCalculator();
    });
  });

  document.getElementById('resetCalcBtn').addEventListener('click', () => {
    state.struckDiscs = new Set([0, 1, 2, 3, 4, 5]);
    state.cadence = 60;
    state.forceUa = 35;
    state.visitors = 150;
    elSliderDiscs.value = 6;
    elSliderCadence.value = 60;
    elSliderVisitors.value = 150;
    elForceBtns.forEach((b) => b.classList.toggle('is-active', Number(b.dataset.force) === 35));
    renderCalculator();
    showToast('CALCULATOR :: RESTORED BASELINE PARAMETERS');
  });

  /* =========================================================
     4. HARDWARE SIGNAL & EVENT STREAM TABLE (#telemetry)
     ========================================================= */
  const TRACE_WINDOW_MS = 1500;

  function getTraceEvents() {
    const m = computePhysics();
    const matId = state.activeMat === 0 ? 'EVT_01_MAT_A_STEP' : 'EVT_01_MAT_B_STEP';
    const matSub = state.activeMat === 0 ? 'Mat A (Discs 01–15)' : 'Mat B (Discs 16–30)';
    return [
      { id: matId, span: 'piezo.floor.compress', sub: matSub, start: 42, duration: 50, dot: 'dot-green', pin: 'ANALOG A0 (PRE-BRIDGE)', signal: `${state.vRaw.toFixed(2)} V pk / ${m.iPeakUa} µA`, status: 'HARVESTING', statusDot: 'dot-green', breach: false },
      { id: 'EVT_02_BRIDGE_RECT', span: 'rectifier.1n4007.conduct', sub: 'Full-wave AC→DC (-1.4V)', start: 46, duration: 52, dot: 'dot-blue', pin: 'BRIDGE BUS (+DC)', signal: `${state.vNet.toFixed(2)} V net DC`, status: 'RECTIFIED', statusDot: 'dot-blue', breach: false },
      { id: 'EVT_03_CAP_CHARGE', span: 'storage.cap_100uf.ramp', sub: '+ΔE into storage bank', start: 64, duration: 145, dot: 'dot-green', pin: 'CAP NODE V_STORE', signal: `+${m.energyStepMj.toFixed(4)} mJ (${state.capVoltage.toFixed(2)} V)`, status: 'CHARGING', statusDot: 'dot-green', breach: false },
      { id: 'EVT_04_ADC_SAMPLE', span: 'uno_r3.adc.analogRead', sub: '10-bit harvest logger', start: 112, duration: 28, dot: 'dot-blue', pin: 'ATMEGA328P :: A0', signal: `ADC ${Math.min(1023, Math.round((state.vNet / 5) * 1023))} / 1023`, status: 'LOGGED', statusDot: 'dot-blue', breach: false },
      { id: 'EVT_05_LED_PULSE', span: 'load.indicator_led.flash', sub: 'Visual harvest confirm', start: 185, duration: 190, dot: 'dot-green', pin: 'LED RAIL (2.0V)', signal: '2.0 mW pulsed indicator', status: 'PASS', statusDot: 'dot-green', breach: false },
      { id: 'EVT_06_LASER_LDR_1', span: state.breachActive ? 'security.ldr_1.BREACH' : 'security.ldr_1.poll', sub: state.breachActive ? 'Beam 1 interrupted (<320)' : 'Beam 1 continuous (842)', start: 420, duration: state.breachActive ? 380 : 120, dot: state.breachActive ? 'dot-alert' : 'dot-green', pin: 'ANALOG A1 (LDR_1)', signal: state.breachActive ? 'ADC 114 :: BEAM BROKEN' : 'ADC 842 :: NOMINAL', status: state.breachActive ? 'BREACH' : 'ARMED', statusDot: state.breachActive ? 'dot-alert' : 'dot-green', breach: state.breachActive },
      { id: 'EVT_07_LASER_LDR_2', span: 'security.ldr_2.poll', sub: 'Beam 2 continuous (868)', start: 690, duration: 135, dot: 'dot-green', pin: 'ANALOG A2 (LDR_2)', signal: 'ADC 868 :: NOMINAL', status: 'ARMED', statusDot: 'dot-green', breach: false },
      { id: state.breachActive ? 'EVT_08_BUZZER_ALARM' : 'EVT_08_BUZZER_IDLE', span: state.breachActive ? 'actuator.buzzer.HIGH' : 'actuator.buzzer.standby', sub: state.breachActive ? '5V alarm latched (D8)' : 'Pin D8 LOW (silent)', start: state.breachActive ? 810 : 960, duration: state.breachActive ? 540 : 180, dot: state.breachActive ? 'dot-alert' : 'dot-muted', pin: 'DIGITAL D8', signal: state.breachActive ? 'HIGH (5.0V) :: 2.4 kHz' : 'LOW (0.0V) :: IDLE', status: state.breachActive ? 'BREACH' : 'STANDBY', statusDot: state.breachActive ? 'dot-alert' : 'dot-muted', breach: state.breachActive }
    ];
  }

  function renderTraceTable() {
    const events = getTraceEvents();
    if (!events.some((e) => e.id === state.selectedEventId)) state.selectedEventId = events[0].id;

    const sidebarList = document.getElementById('traceSidebarList');
    const tableBody = document.getElementById('traceTableBody');
    sidebarList.innerHTML = '';
    tableBody.innerHTML = '';

    events.forEach((ev) => {
      const isSelected = ev.id === state.selectedEventId;
      const isSwept = state.replayMs >= ev.start && state.replayMs <= ev.start + ev.duration;

      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `event-list-item${isSelected ? ' is-selected' : ''}`;
      btn.innerHTML = `
        <span class="event-item-left"><span class="status-dot ${ev.dot}"></span><span class="event-item-id">${ev.id}</span></span>
        <span style="font-size:10px; color:var(--text-muted);">${ev.duration}ms</span>
      `;
      btn.addEventListener('click', () => { state.selectedEventId = ev.id; renderTraceTable(); });
      sidebarList.appendChild(btn);

      const leftPct = (ev.start / TRACE_WINDOW_MS) * 100;
      const widthPct = Math.max(1.8, (ev.duration / TRACE_WINDOW_MS) * 100);
      const headPct = state.replayMs >= 0 ? (state.replayMs / TRACE_WINDOW_MS) * 100 : -1;

      const tr = document.createElement('tr');
      tr.className = `${isSelected ? 'is-selected' : ''} ${isSwept ? 'is-swept' : ''} ${ev.breach ? 'is-breach' : ''}`.trim();
      tr.innerHTML = `
        <td><div class="span-name-cell"><span class="status-dot ${ev.dot}"></span><span>${ev.span}</span><span class="span-sub-tag">${ev.sub}</span></div></td>
        <td style="color:var(--text-muted);">${ev.start}ms</td>
        <td>${ev.duration}ms</td>
        <td class="timeline-col">
          <div class="timeline-track">
            <div class="timeline-bar" style="left:${leftPct.toFixed(2)}%; width:${widthPct.toFixed(2)}%;"></div>
            <div class="timeline-playhead" style="display:${headPct >= 0 ? 'block' : 'none'}; left:${headPct.toFixed(2)}%;"></div>
          </div>
        </td>
      `;
      tr.addEventListener('click', () => { state.selectedEventId = ev.id; renderTraceTable(); });
      tableBody.appendChild(tr);
    });

    renderTraceInspector();
  }

  function renderTraceInspector() {
    const events = getTraceEvents();
    const ev = events.find((e) => e.id === state.selectedEventId) || events[0];
    document.getElementById('inspId').textContent = ev.id;
    document.getElementById('inspPin').textContent = ev.pin;
    document.getElementById('inspSig').textContent = ev.signal;
    document.getElementById('inspStatusText').textContent = ev.status;
    document.getElementById('inspStatusDot').className = `status-dot ${ev.statusDot}`;
  }

  function startTraceReplay() {
    if (state.isReplaying) return;
    state.isReplaying = true;
    const btn = document.getElementById('traceReplayBtn');
    btn.classList.add('is-active');
    btn.textContent = 'SWEEPING...';
    const startTs = performance.now();
    const sweepDur = 1750;

    function tick(now) {
      const elapsed = now - startTs;
      const frac = Math.min(1, elapsed / sweepDur);
      state.replayMs = frac * TRACE_WINDOW_MS;
      const events = getTraceEvents();
      const active = events.find((e) => state.replayMs >= e.start && state.replayMs <= e.start + e.duration);
      if (active) state.selectedEventId = active.id;
      renderTraceTable();

      if (frac < 1) {
        requestAnimationFrame(tick);
      } else {
        state.isReplaying = false;
        state.replayMs = -1;
        btn.classList.remove('is-active');
        btn.textContent = 'REPLAY SWEEP';
        renderTraceTable();
      }
    }
    requestAnimationFrame(tick);
  }

  /* =========================================================
     5. SIMULATED FOOTSTEP, BREACH & TOAST ACTIONS
     ========================================================= */
  let toastTimer = null;
  function showToast(msg) {
    const toast = document.getElementById('stepToast');
    document.getElementById('stepToastText').textContent = msg;
    toast.classList.add('is-visible');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove('is-visible'), 2500);
  }

  function triggerSimulatedStep(overrideMat) {
    const m = computePhysics();
    state.sessionSteps += 1;
    state.activeMat = typeof overrideMat === 'number' ? overrideMat : (state.activeMat === 0 ? 1 : 0);
    state.traceHexCounter += 1;
    state.scopePulseEnergy = 1.0;
    state.cinemaPulseBoost = 1.0;

    state.capVoltage += 0.14;
    if (state.capVoltage > 3.35) state.capVoltage = 2.15;

    document.getElementById('hudStepCount').textContent = String(state.sessionSteps).padStart(4, '0');
    document.getElementById('hudLastPulse').textContent = `${m.iPeakUa} µA`;
    document.getElementById('hudCapVolt').textContent = `${state.capVoltage.toFixed(2)} V`;

    const hexId = '0x' + state.traceHexCounter.toString(16).toUpperCase();
    document.getElementById('traceIdChip').textContent = `TRACE_ID: UNO_R3_${hexId}`;
    state.selectedEventId = state.activeMat === 0 ? 'EVT_01_MAT_A_STEP' : 'EVT_01_MAT_B_STEP';
    renderTraceTable();

    spawnHeroShockwave(state.activeMat === 0 ? 0.42 : 0.58, 0.56, state.activeMat === 0);
    showToast(`STEP #${state.sessionSteps} :: ${state.activeMat === 0 ? 'MAT_A' : 'MAT_B'} · ${m.iPeakUa} µA · +${m.energyStepMj.toFixed(4)} mJ`);
  }

  function toggleLaserBreach() {
    state.breachActive = !state.breachActive;
    const heroDot = document.getElementById('heroLaserDot');
    const heroLabel = document.getElementById('heroLaserLabel');
    const heroBtn = document.getElementById('heroBreachToggle');
    const heroBtnDot = document.getElementById('heroBreachBtnDot');
    const heroBtnText = document.getElementById('heroBreachBtnText');

    const traceSysDot = document.getElementById('traceSystemDot');
    const traceSysLabel = document.getElementById('traceSystemLabel');
    const traceBtn = document.getElementById('traceBreachBtn');
    const traceDot = document.getElementById('traceBreachDot');
    const traceLbl = document.getElementById('traceBreachLabel');

    if (state.breachActive) {
      heroDot.className = 'status-dot dot-alert dot-pulse';
      heroLabel.textContent = 'BREACH // BUZZER ON';
      heroBtn.classList.add('is-alert');
      heroBtnDot.className = 'status-dot dot-alert';
      heroBtnText.textContent = 'RESET TRIPWIRE ALARM';

      traceSysDot.className = 'status-dot dot-alert dot-pulse';
      traceSysLabel.textContent = 'BREACH // PIN D8 HIGH';
      traceBtn.classList.add('is-alert');
      traceDot.className = 'status-dot dot-alert';
      traceLbl.textContent = 'CLEAR BREACH';
      state.selectedEventId = 'EVT_06_LASER_LDR_1';
      showToast('ALERT :: LASER_LDR_1 INTERRUPTED · BUZZER D8 HIGH');
    } else {
      heroDot.className = 'status-dot dot-green';
      heroLabel.textContent = 'LASER ARMED';
      heroBtn.classList.remove('is-alert');
      heroBtnDot.className = 'status-dot dot-muted';
      heroBtnText.textContent = 'TEST TRIPWIRE BREACH';

      traceSysDot.className = 'status-dot dot-green';
      traceSysLabel.textContent = 'ARMED // NOMINAL';
      traceBtn.classList.remove('is-alert');
      traceDot.className = 'status-dot dot-muted';
      traceLbl.textContent = 'SIMULATE BREACH';
      state.selectedEventId = 'EVT_01_MAT_A_STEP';
      showToast('SECURITY :: LASER BEAMS NOMINAL · ALARM CLEARED');
    }
    renderTraceTable();
  }

  document.getElementById('headerSimulateBtn').addEventListener('click', () => triggerSimulatedStep());
  document.getElementById('mobileSimulateBtn').addEventListener('click', () => { closeDrawer(); triggerSimulatedStep(); });
  document.getElementById('traceSimStepBtn').addEventListener('click', () => triggerSimulatedStep());
  document.getElementById('traceReplayBtn').addEventListener('click', startTraceReplay);
  document.getElementById('heroBreachToggle').addEventListener('click', toggleLaserBreach);
  document.getElementById('traceBreachBtn').addEventListener('click', toggleLaserBreach);

  window.addEventListener('keydown', (e) => {
    if (e.code === 'Space' && !['INPUT', 'BUTTON', 'A'].includes(document.activeElement.tagName)) {
      e.preventDefault();
      triggerSimulatedStep();
    }
  });

  /* =========================================================
     6. MOBILE DRAWER
     ========================================================= */
  const mobileDrawer = document.getElementById('mobileDrawer');
  function openDrawer() { mobileDrawer.classList.add('is-open'); mobileDrawer.setAttribute('aria-hidden', 'false'); document.body.style.overflow = 'hidden'; }
  function closeDrawer() { mobileDrawer.classList.remove('is-open'); mobileDrawer.setAttribute('aria-hidden', 'true'); document.body.style.overflow = ''; }
  document.getElementById('openMobileMenu').addEventListener('click', openDrawer);
  document.getElementById('closeMobileMenu').addEventListener('click', closeDrawer);
  document.querySelectorAll('.mobile-nav-link').forEach((l) => l.addEventListener('click', closeDrawer));

  /* =========================================================
     7. HERO 3D PERSPECTIVE LASER CORRIDOR CANVAS
     ========================================================= */
  const heroCanvas = document.getElementById('heroTunnelCanvas');
  const hCtx = heroCanvas.getContext('2d');
  const heroShockwaves = [];
  const heroDiscEnergies = new Float32Array(30);
  let heroTargetPx = 0, heroTargetPy = 0, heroPx = 0, heroPy = 0;

  function resizeCanvas(canvas, ctx) {
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const rect = canvas.parentElement.getBoundingClientRect();
    canvas.width = Math.max(1, Math.floor(rect.width * dpr));
    canvas.height = Math.max(1, Math.floor(rect.height * dpr));
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }

  function spawnHeroShockwave(nx, ny, isGreen) {
    heroShockwaves.push({ nx, ny, born: performance.now() / 1000, isGreen });
    const startIdx = isGreen ? 0 : 15;
    const count = Math.max(1, state.struckDiscs.size);
    for (let i = 0; i < count; i++) {
      heroDiscEnergies[(startIdx + i) % 30] = 1.0;
    }
  }

  heroCanvas.addEventListener('pointermove', (e) => {
    const rect = heroCanvas.getBoundingClientRect();
    heroTargetPx = ((e.clientX - rect.left) / rect.width - 0.5) * 2;
    heroTargetPy = ((e.clientY - rect.top) / rect.height - 0.5) * 2;
  });

  heroCanvas.addEventListener('pointerdown', (e) => {
    const rect = heroCanvas.getBoundingClientRect();
    const nx = (e.clientX - rect.left) / rect.width;
    const ny = (e.clientY - rect.top) / rect.height;
    spawnHeroShockwave(nx, ny, nx < 0.5);
    triggerSimulatedStep(nx < 0.5 ? 0 : 1);
  });

  function lerp(a, b, t) { return a + (b - a) * t; }

  function drawHeroLaser(ctx, sx, sy, ex, ey, t, breached, phase) {
    const flick = breached ? (0.55 + 0.45 * Math.sin(t * 28)) : (0.65 + 0.25 * Math.sin(t * 3.6 + phase));
    const ax = breached ? lerp(sx, ex, 0.48) : ex;
    const ay = breached ? lerp(sy, ey, 0.48) : ey;
    const rgb = breached ? '237,237,237' : '82,168,255';

    ctx.beginPath(); ctx.moveTo(sx, sy); ctx.lineTo(ax, ay);
    ctx.strokeStyle = `rgba(${rgb}, ${0.16 * flick})`; ctx.lineWidth = 10; ctx.stroke();

    ctx.beginPath(); ctx.moveTo(sx, sy); ctx.lineTo(ax, ay);
    ctx.strokeStyle = `rgba(${rgb}, ${0.86 * flick})`; ctx.lineWidth = 1.8; ctx.stroke();

    ctx.beginPath(); ctx.arc(sx, sy, 3.8, 0, Math.PI * 2); ctx.fillStyle = `rgb(${rgb})`; ctx.fill();
    ctx.beginPath(); ctx.arc(ax, ay, breached ? 5.2 : 3.4, 0, Math.PI * 2);
    ctx.fillStyle = breached ? '#ededed' : '#62c073'; ctx.fill();

    for (let p = 0; p < 5; p++) {
      const f = (t * 0.45 + p / 5 + phase * 0.1) % 1;
      ctx.beginPath();
      ctx.arc(lerp(sx, ax, f), lerp(sy, ay, f), 1.8, 0, Math.PI * 2);
      ctx.fillStyle = `rgba(255,255,255,${(1 - f) * 0.72})`;
      ctx.fill();
    }
  }

  function drawHeroTunnel(t) {
    const rect = heroCanvas.parentElement.getBoundingClientRect();
    const w = rect.width, h = rect.height;
    hCtx.clearRect(0, 0, w, h);

    heroPx += (heroTargetPx - heroPx) * 0.08;
    heroPy += (heroTargetPy - heroPy) * 0.08;

    // Subtle grid
    hCtx.strokeStyle = 'rgba(255,255,255,0.032)';
    hCtx.lineWidth = 1;
    hCtx.beginPath();
    for (let x = (heroPx * 14) % 46; x < w; x += 46) { hCtx.moveTo(x, 0); hCtx.lineTo(x, h); }
    for (let y = (heroPy * 10) % 46; y < h; y += 46) { hCtx.moveTo(0, y); hCtx.lineTo(w, y); }
    hCtx.stroke();

    const vpX = w * (0.52 + heroPx * 0.08 + Math.sin(t * 0.42) * 0.014);
    const vpY = h * (0.34 + heroPy * 0.05 + Math.cos(t * 0.35) * 0.01);

    const oHW = w * 0.58, oT = h * 0.02, oB = h * 0.88;
    const iHW = w * 0.14, iT = vpY - h * 0.11, iB = vpY + h * 0.13;

    // Corner rays
    hCtx.strokeStyle = 'rgba(255,255,255,0.14)';
    hCtx.lineWidth = 1.1;
    [
      [vpX - oHW, oT, vpX - iHW, iT], [vpX + oHW, oT, vpX + iHW, iT],
      [vpX - oHW, oB, vpX - iHW, iB], [vpX + oHW, oB, vpX + iHW, iB]
    ].forEach(([x1, y1, x2, y2]) => { hCtx.beginPath(); hCtx.moveTo(x1, y1); hCtx.lineTo(x2, y2); hCtx.stroke(); });

    // Depth ribs
    for (let i = 0; i <= 8; i++) {
      const pt = (i / 8) * (i / 8);
      const lx = lerp(vpX - iHW, vpX - oHW, pt), rx = lerp(vpX + iHW, vpX + oHW, pt);
      const ty = lerp(iT, oT, pt), by = lerp(iB, oB, pt);
      hCtx.strokeStyle = `rgba(255,255,255,${0.05 + 0.13 * pt})`;
      hCtx.strokeRect(lx, ty, rx - lx, by - ty);
    }

    // Center floor seam
    hCtx.beginPath(); hCtx.moveTo(vpX, iB); hCtx.lineTo(vpX, oB);
    hCtx.strokeStyle = 'rgba(82,168,255,0.26)'; hCtx.stroke();

    // 30 projected piezo discs
    for (let r = 0; r < 6; r++) {
      const df = (r + 0.55) / 6;
      const pz = 0.16 + 0.80 * df * df;
      const ry = lerp(iB, oB, pz);
      const rL = lerp(vpX - iHW, vpX - oHW, pz), rR = lerp(vpX + iHW, vpX + oHW, pz);
      for (let c = 0; c < 5; c++) {
        const idx = r * 5 + c;
        if (heroDiscEnergies[idx] > 0.005) heroDiscEnergies[idx] *= 0.945; else heroDiscEnergies[idx] = 0;
        const dx = rL + (rR - rL) * (0.12 + 0.76 * ((c + 0.5) / 5));
        const wave = (0.5 + 0.5 * Math.sin(t * 2.2 - r * 0.75 + c * 0.4)) * 0.26;
        const en = Math.min(1, heroDiscEnergies[idx] + wave);
        const radX = (4.5 + 10.5 * pz) * (1 + heroDiscEnergies[idx] * 0.22);
        const radY = radX * 0.34;

        hCtx.beginPath();
        hCtx.ellipse(dx, ry, radX, radY, 0, 0, Math.PI * 2);
        hCtx.strokeStyle = heroDiscEnergies[idx] > 0.15
          ? `rgba(98,192,115,${0.35 + en * 0.65})`
          : `rgba(82,168,255,${0.16 + en * 0.42})`;
        hCtx.lineWidth = heroDiscEnergies[idx] > 0.15 ? 1.8 : 1;
        hCtx.stroke();
      }
    }

    drawHeroLaser(hCtx, lerp(vpX - iHW, vpX - oHW, 0.35), lerp(iT, oT, 0.22) + h * 0.08, lerp(vpX + iHW, vpX + oHW, 0.72), lerp(iB, oB, 0.52), t, state.breachActive, 0);
    drawHeroLaser(hCtx, lerp(vpX + iHW, vpX + oHW, 0.28), lerp(iT, oT, 0.30) + h * 0.11, lerp(vpX - iHW, vpX - oHW, 0.78), lerp(iB, oB, 0.68), t, false, 2.1);

    for (let i = heroShockwaves.length - 1; i >= 0; i--) {
      const sw = heroShockwaves[i];
      const prog = (t - sw.born) / 1.8;
      if (prog >= 1) { heroShockwaves.splice(i, 1); continue; }
      const eased = 1 - Math.pow(1 - prog, 3);
      const r = 12 + eased * w * 0.48;
      hCtx.beginPath();
      hCtx.ellipse(sw.nx * w, sw.ny * h, r, r * 0.42, 0, 0, Math.PI * 2);
      hCtx.strokeStyle = sw.isGreen ? `rgba(98,192,115,${(1 - prog) * 0.75})` : `rgba(82,168,255,${(1 - prog) * 0.75})`;
      hCtx.lineWidth = 1.6;
      hCtx.stroke();
    }
  }

  /* =========================================================
     8. CONTINUOUS SCROLL-SCRUBBED 5-ACT 3D DIGITAL ART SEQUENCE
     ========================================================= */
  const scrollTrack = document.getElementById('journey');
  const artCanvas = document.getElementById('scrollArtCanvas');
  const aCtx = artCanvas.getContext('2d');
  const actButtons = document.querySelectorAll('.act-pill-btn');

  const ACTS = [
    {
      tag: 'ACT 01 / 05 :: ARCHITECTURAL ENVELOPE',
      title: '5.0m × 1.25m × 3.0m Laser Security Corridor',
      desc: 'Scroll smoothly to fly through the sustainable cardboard-and-bamboo tunnel as dual optical laser-LDR tripwire beams ignite across the 6.25 m² walkway.',
      l: 'FOOTPRINT 6.25 m²', m: 'BEAMS 2 × LASER-LDR', r: 'FRAME BAMBOO + CARDBOARD', dot: 'dot-blue'
    },
    {
      tag: 'ACT 02 / 05 :: EXPLODED TRANSDUCER LAYERS',
      title: '60 GSM Bubble-Wrap Cushion & 30-Disc Array',
      desc: 'The walking floor separates vertically in 3D: protective top mat, hexagonal 60 GSM elastic air-cell cushion (+42% impact survival), and 30 ceramic 34mm discs wired in 2 × 15 parallel rows.',
      l: 'CUSHION 60 GSM HEX', m: 'ARRAY 2 × 15 PARALLEL', r: 'SURVIVAL +42% FLEX', dot: 'dot-blue'
    },
    {
      tag: 'ACT 03 / 05 :: MECHANICAL-TO-ELECTRICAL SURGE',
      title: 'Harmonic Deflection & Micro-Charge Emission',
      desc: 'Each footfall compresses the parallel ceramic discs for 50 ms, generating summing AC current spikes up to 1,500 µA (1.50 mA) and launching charge carriers down the bus.',
      l: 'PULSE WIDTH 50 ms', m: 'RAW PEAK 3.80 V AC', r: 'MAX BURST 1.50 mA', dot: 'dot-green'
    },
    {
      tag: 'ACT 04 / 05 :: POWER CONDITIONING STAGE',
      title: '1N4007 Full-Bridge Rectifier & 100 µF Storage',
      desc: 'Oscillating AC bursts converge into a 4-diode 1N4007 full-bridge diamond (-1.4V forward drop), emerging as laminar 2.4V DC pulses that fill the storage capacitor bank.',
      l: 'BRIDGE 4 × 1N4007', m: 'V_NET 2.40 V DC', r: 'STORAGE 100 µF BANK', dot: 'dot-green'
    },
    {
      tag: 'ACT 05 / 05 :: CLOSED-LOOP TELEMETRY',
      title: 'Arduino Uno R3 ADC Logging & Tripwire Logic',
      desc: 'The ATmega328P continuously polls analog pin A0 for piezo harvest thresholds while monitoring LDR pins A1/A2—latching digital pin D8 buzzer immediately on beam breach.',
      l: 'MCU ARDUINO UNO R3', m: 'ADC 10-BIT A0/A1/A2', r: 'ALARM D8 BUZZER', dot: 'dot-green'
    }
  ];

  let targetScrollP = 0, smoothScrollP = 0, lastActIdx = -1;
  let orbitYaw = 0, isDraggingArt = false, lastDragX = 0;

  artCanvas.addEventListener('pointerdown', (e) => {
    isDraggingArt = true;
    lastDragX = e.clientX;
    state.cinemaPulseBoost = 1.0;
    triggerSimulatedStep();
  });
  window.addEventListener('pointermove', (e) => {
    if (!isDraggingArt) return;
    orbitYaw = Math.max(-1.1, Math.min(1.1, orbitYaw + (e.clientX - lastDragX) * 0.0065));
    lastDragX = e.clientX;
  });
  window.addEventListener('pointerup', () => { isDraggingArt = false; });

  actButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const target = Number(btn.dataset.target);
      const trackTop = scrollTrack.getBoundingClientRect().top + window.scrollY;
      const maxTravel = scrollTrack.offsetHeight - window.innerHeight;
      window.scrollTo({ top: trackTop + target * maxTravel, behavior: 'smooth' });
    });
  });

  function updateScrollMetrics() {
    const docMax = Math.max(1, document.documentElement.scrollHeight - window.innerHeight);
    document.getElementById('globalScrollBar').style.width = `${(window.scrollY / docMax) * 100}%`;

    const rect = scrollTrack.getBoundingClientRect();
    const maxTravel = Math.max(1, scrollTrack.offsetHeight - window.innerHeight);
    targetScrollP = Math.max(0, Math.min(1, -rect.top / maxTravel));
  }
  window.addEventListener('scroll', updateScrollMetrics, { passive: true });

  function smoothStep(e0, e1, x) {
    const t = Math.max(0, Math.min(1, (x - e0) / (e1 - e0)));
    return t * t * (3 - 2 * t);
  }
  function smoothBell(x, s, e) {
    const mid = (s + e) * 0.5;
    return smoothStep(s, mid, x) * (1 - smoothStep(mid, e, x));
  }

  function drawScrollCinema(t) {
    smoothScrollP += (targetScrollP - smoothScrollP) * 0.12;
    if (state.cinemaPulseBoost > 0.005) state.cinemaPulseBoost *= 0.94; else state.cinemaPulseBoost = 0;
    if (!isDraggingArt) orbitYaw *= 0.985;

    const p = smoothScrollP;
    const pctStr = String(Math.round(p * 100)).padStart(3, '0') + '%';
    document.getElementById('cinemaTopPct').textContent = pctStr;
    document.getElementById('cinemaPctBig').textContent = pctStr;
    document.getElementById('cinemaScrubFill').style.width = `${p * 100}%`;

    const actIdx = p < 0.20 ? 0 : p < 0.42 ? 1 : p < 0.64 ? 2 : p < 0.84 ? 3 : 4;
    if (actIdx !== lastActIdx) {
      lastActIdx = actIdx;
      const act = ACTS[actIdx];
      document.getElementById('cinemaStageTag').textContent = act.tag;
      document.getElementById('cinemaStageTitle').textContent = act.title;
      document.getElementById('cinemaStageDesc').textContent = act.desc;
      document.getElementById('cinemaMetricL').textContent = act.l;
      document.getElementById('cinemaMetricM').textContent = act.m;
      document.getElementById('cinemaMetricR').textContent = act.r;
      document.getElementById('cinemaStageDot').className = `status-dot ${act.dot} dot-pulse`;
      actButtons.forEach((b, i) => b.classList.toggle('is-active', i === actIdx));
    }

    const rect = artCanvas.parentElement.getBoundingClientRect();
    const w = rect.width, h = rect.height;
    aCtx.clearRect(0, 0, w, h);

    const cx = w * 0.5, cy = h * 0.45;
    const baseScale = Math.min(w, h) * 0.34;
    const yaw = -0.55 + p * 2.15 + Math.sin(t * 0.35) * 0.06 + orbitYaw;
    const pitch = 0.44 + Math.sin(p * Math.PI * 1.6) * 0.22;
    const zoom = baseScale * (0.96 + Math.sin(p * Math.PI) * 0.18);

    function proj(x, y, z) {
      const cyw = Math.cos(yaw), syw = Math.sin(yaw);
      const x1 = x * cyw - z * syw, z1 = x * syw + z * cyw;
      const cpt = Math.cos(pitch), spt = Math.sin(pitch);
      const y2 = y * cpt - z1 * spt, z2 = y * spt + z1 * cpt;
      const persp = 4.6 / (4.6 + z2 * 0.72);
      return [cx + x1 * zoom * persp, cy + y2 * zoom * persp];
    }

    function edge3D(a, b, color, width) {
      const p1 = proj(a[0], a[1], a[2]);
      const p2 = proj(b[0], b[1], b[2]);
      aCtx.beginPath(); aCtx.moveTo(p1[0], p1[1]); aCtx.lineTo(p2[0], p2[1]);
      aCtx.strokeStyle = color; aCtx.lineWidth = width || 1.2; aCtx.stroke();
    }

    // Radar backdrop rings
    for (let r = 1; r <= 4; r++) {
      aCtx.beginPath(); aCtx.arc(cx, cy, baseScale * 0.45 * r, 0, Math.PI * 2);
      aCtx.strokeStyle = 'rgba(255,255,255,0.035)'; aCtx.lineWidth = 1; aCtx.stroke();
    }

    const wCorr = smoothBell(p, 0.0, 0.28) + smoothStep(0.80, 0.96, p) * 0.75;
    const wExpl = smoothBell(p, 0.16, 0.56);
    const wKin = smoothBell(p, 0.38, 0.74);
    const wRect = smoothBell(p, 0.58, 0.90);
    const wUno = smoothStep(0.76, 0.94, p);

    // LAYER A: Corridor Wireframe & Laser Ignition
    if (wCorr > 0.02) {
      const dp = Math.max(smoothStep(0.0, 0.16, p), p > 0.7 ? 1 : 0);
      const hL = 1.65 * dp, hW = 0.62, topY = -0.78, botY = 0.42;
      for (let i = 0; i <= 6; i++) {
        const x = -hL + (2 * hL * i) / 6;
        const al = wCorr * (0.12 + 0.12 * (i % 2));
        const col = `rgba(255,255,255,${al})`;
        edge3D([x, topY, -hW], [x, topY, hW], col, 1.1);
        edge3D([x, botY, -hW], [x, botY, hW], col, 1.1);
        edge3D([x, topY, -hW], [x, botY, -hW], col, 1.1);
        edge3D([x, topY, hW], [x, botY, hW], col, 1.1);
      }
      edge3D([-hL, topY, -hW], [hL, topY, -hW], `rgba(255,255,255,${wCorr * 0.32})`, 1.4);
      edge3D([-hL, topY, hW], [hL, topY, hW], `rgba(255,255,255,${wCorr * 0.32})`, 1.4);
      edge3D([-hL, botY, -hW], [hL, botY, -hW], `rgba(82,168,255,${wCorr * 0.36})`, 1.4);
      edge3D([-hL, botY, hW], [hL, botY, hW], `rgba(82,168,255,${wCorr * 0.36})`, 1.4);

      const lIgn = Math.max(smoothStep(0.06, 0.20, p), wUno);
      if (lIgn > 0.02) {
        const b1End = state.breachActive ? [0, 0.02, 0] : [hL * 0.35, botY * 0.65, hW];
        const rgb1 = state.breachActive ? '237,237,237' : '82,168,255';
        edge3D([-hL * 0.65, topY * 0.42, -hW], b1End, `rgba(${rgb1},${wCorr * lIgn * 0.22})`, 9);
        edge3D([-hL * 0.65, topY * 0.42, -hW], b1End, `rgba(${rgb1},${wCorr * lIgn * 0.9})`, 1.8);
        edge3D([hL * 0.62, topY * 0.30, hW], [-hL * 0.25, botY * 0.72, -hW], `rgba(82,168,255,${wCorr * lIgn * 0.2})`, 8);
        edge3D([hL * 0.62, topY * 0.30, hW], [-hL * 0.25, botY * 0.72, -hW], `rgba(82,168,255,${wCorr * lIgn * 0.85})`, 1.6);
      }
    }

    // LAYER B & C: Exploded 60 GSM Cushion + 30-Disc Piezo Array + Kinetic Wave
    const fVis = Math.min(1, wCorr * 0.85 + wExpl + wKin + wUno * 0.8);
    if (fVis > 0.02) {
      const dip = wKin * (0.5 + 0.5 * Math.sin(t * 4.2 + p * 12)) * 0.24 + state.cinemaPulseBoost * 0.14;
      const sep = Math.max(0.02, wExpl * 0.42 - dip);
      const bY = 0.42;

      if (wExpl > 0.05) {
        const ty = bY - sep * 2;
        const c = [[-1.45, ty, -0.58], [1.45, ty, -0.58], [1.45, ty, 0.58], [-1.45, ty, 0.58]];
        for (let i = 0; i < 4; i++) edge3D(c[i], c[(i + 1) % 4], `rgba(255,255,255,${wExpl * 0.35})`, 1.2);
      }

      if (wExpl > 0.05 || wKin > 0.05) {
        const hv = Math.min(1, wExpl + wKin * 0.65);
        const cy2 = bY - sep;
        for (let r = 0; r < 3; r++) {
          for (let c = 0; c < 7; c++) {
            const x = -1.25 + c * 0.41 + (r % 2 === 1 ? 0.20 : 0);
            const z = -0.36 + r * 0.36;
            const flex = wKin > 0.05 ? Math.sin(Math.hypot(x, z) * 5.2 - t * 5.5 - p * 18) * 0.09 * wKin : 0;
            const pt = proj(x, cy2 + flex, z);
            aCtx.beginPath(); aCtx.arc(pt[0], pt[1], (7.5 + hv * 4.5) * (1 + flex * 1.4), 0, Math.PI * 2);
            aCtx.strokeStyle = `rgba(82,168,255,${hv * 0.38})`; aCtx.lineWidth = 1; aCtx.stroke();
          }
        }
      }

      const activeCount = Math.max(1, state.struckDiscs.size);
      for (let r = 0; r < 3; r++) {
        const z = -0.38 + r * 0.38;
        edge3D([-1.38, bY, z], [1.38, bY, z], `rgba(82,168,255,${fVis * 0.28})`, 1.1);
        for (let c = 0; c < 10; c++) {
          const idx = r * 10 + c;
          const x = -1.24 + c * 0.275 + (c >= 5 ? 0.14 : -0.14);
          const dist = Math.hypot(x, z);
          const wh = (wKin > 0.05 || state.cinemaPulseBoost > 0.05)
            ? Math.sin(dist * 6.5 - t * 6.5 - p * 22) * (0.14 * wKin + 0.10 * state.cinemaPulseBoost) : 0;
          const pt = proj(x, bY + wh, z);
          const en = idx < activeCount;
          const glow = en ? 0.45 + 0.55 * Math.sin(t * 4.5 - dist * 3 + p * 10) : 0.18;
          const isGreen = en && (wKin > 0.2 || state.cinemaPulseBoost > 0.2 || wUno > 0.2);
          const stroke = isGreen
            ? `rgba(98,192,115,${fVis * (0.35 + 0.65 * glow)})`
            : en ? `rgba(82,168,255,${fVis * (0.45 + 0.55 * glow)})` : `rgba(255,255,255,${fVis * 0.22})`;

          const rad = 5.5 + (en ? 2.2 : 0) + state.cinemaPulseBoost * 2.5;
          aCtx.beginPath(); aCtx.arc(pt[0], pt[1], rad, 0, Math.PI * 2);
          aCtx.strokeStyle = stroke; aCtx.lineWidth = en ? 1.6 : 1; aCtx.stroke();

          if (wKin > 0.12 && en && idx % 2 === 0) {
            const pT = (t * 0.9 + idx * 0.17 + p * 3) % 1;
            const pPt = proj(x, bY - pT * 1.15, z);
            aCtx.beginPath(); aCtx.moveTo(pt[0], pt[1]); aCtx.lineTo(pPt[0], pPt[1]);
            aCtx.strokeStyle = `rgba(98,192,115,${wKin * (1 - pT) * 0.65})`; aCtx.lineWidth = 1; aCtx.stroke();
            aCtx.beginPath(); aCtx.arc(pPt[0], pPt[1], 2.4 * (1 - pT * 0.5), 0, Math.PI * 2);
            aCtx.fillStyle = idx % 4 === 0 ? `rgba(82,168,255,${wKin * (1 - pT)})` : `rgba(98,192,115,${wKin * (1 - pT)})`;
            aCtx.fill();
          }
        }
      }
    }

    // LAYER D: 1N4007 Full-Bridge Diamond & 100 uF Capacitor Bank
    if (wRect > 0.02) {
      const bx = -0.32, by = -0.18, bs = 0.58;
      const nodes = [[bx, by - bs, 0], [bx + bs, by, 0], [bx, by + bs, 0], [bx - bs, by, 0]];
      for (let i = 0; i < 4; i++) {
        const a = nodes[i], b = nodes[(i + 1) % 4];
        edge3D(a, b, i % 2 === 0 ? `rgba(82,168,255,${wRect * 0.85})` : `rgba(98,192,115,${wRect * 0.85})`, 2.2);
        const mid = proj((a[0] + b[0]) * 0.5, (a[1] + b[1]) * 0.5, 0);
        aCtx.beginPath(); aCtx.arc(mid[0], mid[1], 4, 0, Math.PI * 2);
        aCtx.fillStyle = `rgba(255,255,255,${wRect * 0.9})`; aCtx.fill();
      }
      for (let k = 0; k < 8; k++) {
        const ft = (t * 0.75 + k / 8 + p * 2) % 1;
        const px = -1.55 + ft * ((bx - bs) + 1.55);
        const py = by + Math.sin(ft * 14 + t * 8) * 0.16;
        const pt = proj(px, py, 0);
        aCtx.beginPath(); aCtx.arc(pt[0], pt[1], 3.2, 0, Math.PI * 2);
        aCtx.fillStyle = `rgba(82,168,255,${wRect * (0.25 + 0.75 * ft)})`; aCtx.fill();
      }

      const capX = 0.88, capY = -0.18, capR = 0.34, capH = 0.88;
      edge3D(nodes[1], [capX - capR, capY, 0], `rgba(98,192,115,${wRect * 0.65})`, 1.8);
      for (let k = 0; k < 6; k++) {
        const ft = (t * 0.9 + k / 6) % 1;
        const pt = proj(lerp(nodes[1][0], capX - capR, ft), capY, 0);
        aCtx.beginPath(); aCtx.arc(pt[0], pt[1], 3.3, 0, Math.PI * 2);
        aCtx.fillStyle = `rgba(98,192,115,${wRect})`; aCtx.fill();
      }
      const fillLvl = smoothStep(0.60, 0.86, p);
      for (let lv = 0; lv <= 7; lv++) {
        const frac = lv / 7;
        const ry = capY + capH * 0.5 - frac * capH;
        const chg = frac <= fillLvl;
        aCtx.beginPath();
        for (let s = 0; s <= 18; s++) {
          const ang = (s / 18) * Math.PI * 2;
          const pt = proj(capX + Math.cos(ang) * capR, ry, Math.sin(ang) * capR);
          if (s === 0) aCtx.moveTo(pt[0], pt[1]); else aCtx.lineTo(pt[0], pt[1]);
        }
        aCtx.strokeStyle = chg ? `rgba(98,192,115,${wRect * 0.88})` : `rgba(255,255,255,${wRect * 0.22})`;
        aCtx.lineWidth = chg ? 1.8 : 1; aCtx.stroke();
      }
    }

    // LAYER E: Arduino Uno R3 Die & Closed-Loop Pin Bus
    if (wUno > 0.02) {
      const by = -0.34, bw = 0.72, bd = 0.48;
      const bc = [[-bw, by, -bd], [bw, by, -bd], [bw, by, bd], [-bw, by, bd]];
      for (let i = 0; i < 4; i++) edge3D(bc[i], bc[(i + 1) % 4], `rgba(82,168,255,${wUno * 0.85})`, 2);
      const dc = [[-0.34, by - 0.04, -0.16], [0.34, by - 0.04, -0.16], [0.34, by - 0.04, 0.16], [-0.34, by - 0.04, 0.16]];
      for (let i = 0; i < 4; i++) edge3D(dc[i], dc[(i + 1) % 4], `rgba(98,192,115,${wUno * 0.95})`, 2.2);

      [-0.52, -0.18, 0.18, 0.52].forEach((px, idx) => {
        const a = [px, by, bd], b = [px * 1.45, 0.42, 0.38];
        const rgb = (idx === 3 && state.breachActive) ? '237,237,237' : (idx % 2 === 0 ? '82,168,255' : '98,192,115');
        edge3D(a, b, `rgba(${rgb},${wUno * 0.42})`, 1.2);
        const ptT = (t * 1.15 + idx * 0.25) % 1;
        const pt = proj(lerp(a[0], b[0], ptT), lerp(a[1], b[1], ptT), lerp(a[2], b[2], ptT));
        aCtx.beginPath(); aCtx.arc(pt[0], pt[1], 3.2, 0, Math.PI * 2);
        aCtx.fillStyle = `rgba(${rgb},${wUno})`; aCtx.fill();
      });
    }
  }

  /* =========================================================
     9. LIVE DUAL-CHANNEL RECTIFICATION OSCILLOSCOPE
     ========================================================= */
  const scopeCanvas = document.getElementById('scopeCanvas');
  const sCtx = scopeCanvas.getContext('2d');
  let scopePhase = 0;

  function drawOscilloscope() {
    const w = scopeCanvas.width, h = scopeCanvas.height;
    const midY = h * 0.58;
    const m = computePhysics();
    sCtx.clearRect(0, 0, w, h);

    sCtx.strokeStyle = 'rgba(255,255,255,0.06)';
    sCtx.lineWidth = 1;
    sCtx.beginPath();
    sCtx.moveTo(0, midY); sCtx.lineTo(w, midY);
    for (let x = 0; x < w; x += 60) { sCtx.moveTo(x, 0); sCtx.lineTo(x, h); }
    sCtx.stroke();

    scopePhase += 0.025 + (state.cadence / 120) * 0.06;
    state.scopePulseEnergy *= 0.94;
    const amp = 0.38 + (m.utilPct / 100) * 0.52 + state.scopePulseEnergy * 0.16;

    sCtx.beginPath(); sCtx.strokeStyle = '#52a8ff'; sCtx.lineWidth = 1.5;
    for (let x = 0; x <= w; x += 4) {
      const t = (x / w) * Math.PI * 5.8 - scopePhase;
      const env = Math.pow(Math.max(0, Math.sin(t * 0.36)), 4);
      const y = midY - Math.sin(t * 3.8) * env * (h * 0.40 * amp);
      if (x === 0) sCtx.moveTo(x, y); else sCtx.lineTo(x, y);
    }
    sCtx.stroke();

    sCtx.beginPath(); sCtx.strokeStyle = '#62c073'; sCtx.lineWidth = 1.8;
    for (let x = 0; x <= w; x += 4) {
      const t = (x / w) * Math.PI * 5.8 - scopePhase;
      const env = Math.pow(Math.max(0, Math.sin(t * 0.36)), 4);
      const rect = Math.max(0, Math.abs(Math.sin(t * 3.8)) * env - 0.28) * (h * 0.42 * amp);
      const y = midY - rect;
      if (x === 0) sCtx.moveTo(x, y); else sCtx.lineTo(x, y);
    }
    sCtx.stroke();
  }

  /* =========================================================
     10. SCROLL REVEALS & 60FPS ANIMATION LOOP
     ========================================================= */
  if ('IntersectionObserver' in window) {
    const io = new IntersectionObserver((entries) => {
      entries.forEach((en) => {
        if (en.isIntersecting) { en.target.classList.add('is-in'); io.unobserve(en.target); }
      });
    }, { threshold: 0.08 });
    document.querySelectorAll('.reveal').forEach((el) => io.observe(el));
  } else {
    document.querySelectorAll('.reveal').forEach((el) => el.classList.add('is-in'));
  }

  function handleResize() {
    resizeCanvas(heroCanvas, hCtx);
    resizeCanvas(artCanvas, aCtx);
    updateScrollMetrics();
  }
  window.addEventListener('resize', handleResize);
  handleResize();
  renderCalculator();
  renderTraceTable();
  setTimeout(() => spawnHeroShockwave(0.45, 0.56, true), 400);

  function frame(now) {
    const t = now / 1000;
    drawHeroTunnel(t);
    drawScrollCinema(t);
    drawOscilloscope();
    requestAnimationFrame(frame);
  }
  requestAnimationFrame(frame);
})();
