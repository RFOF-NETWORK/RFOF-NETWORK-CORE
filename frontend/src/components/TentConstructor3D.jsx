import React, { useState, useEffect, useRef } from 'react';

/**
 * TentConstructor3D
 * Mathematische 3D-Konstruktions-Engine für das autarke RFOF-Zeltsystem.
 * 
 * PHYSISCHE MARKEN-SPEZIFIKATIONEN:
 * - 3x3x2.60m Giebelkonstruktion
 * - Außenhaut: AUSSCHLIESSLICH 340g/m² kratzfester Baumwoll-Canvas (kein Ripstop/Nylon)
 * - Bodenwanne: 550g/m² PVC-LKW-Plane mit 15cm Stehwasserkante
 * - Sicherheitsschleuse: 1x1m Eingangsbereich mit exakt 3 hintereinandergeschalteten Reißverschlusstüren
 * - Trägersystem: Tasche 2 (Air-Frame) oder Tasche 3 (Alu-Teleskop 7075-T6)
 */
export default function TentConstructor3D({ onMintNec }) {
  // Geometrische Dimensionen (in Metern)
  const WIDTH = 3.00;
  const LENGTH = 3.00;
  const RIDGE_HEIGHT = 2.60;
  const WALL_HEIGHT = 1.60;
  const GABLE_HEIGHT = RIDGE_HEIGHT - WALL_HEIGHT; // 1.00 m
  const RIM_HEIGHT = 0.15; // 15 cm Stehwasserkante
  const AIRLOCK_W = 1.00;
  const AIRLOCK_L = 1.00;
  const AIRLOCK_H = 1.90;

  // Konfigurations-Zustand
  const [frameSystem, setFrameSystem] = useState('AIR_FRAME_BAG_2'); // AIR_FRAME_BAG_2 oder ALU_POLES_BAG_3
  const [hasAirlock3Doors, setHasAirlock3Doors] = useState(true);
  const [hasSolar120W, setHasSolar120W] = useState(true);
  const [hasStoveJack, setHasStoveJack] = useState(false);
  const [rotationAngle, setRotationAngle] = useState(35);
  const [tiltAngle, setTiltAngle] = useState(25);
  const [isRotating, setIsRotating] = useState(false);
  const [activeTab, setActiveTab] = useState('3D'); // '3D', 'MATH', 'CUTS'

  const canvasRef = useRef(null);

  // --- MATHEMATISCHE BERECHNUNGEN (PHYSICS & STRUCTURAL CALCULATIONS) ---
  // 1. Dachneigungswinkel theta = arctan(Gable / (Width / 2))
  const halfWidth = WIDTH / 2; // 1.50 m
  const roofAngleRad = Math.atan(GABLE_HEIGHT / halfWidth);
  const roofAngleDeg = (roofAngleRad * 180 / Math.PI).toFixed(2); // 33.69°
  
  // 2. Sparrenlänge / Rafter Length s = sqrt(halfWidth^2 + gableHeight^2)
  const rafterLength = Math.sqrt(Math.pow(halfWidth, 2) + Math.pow(GABLE_HEIGHT, 2)); // ~1.8028 m

  // 3. Flächenberechnung Canvas-Außenhaut (340g/m²)
  const roofArea = 2 * (LENGTH * rafterLength); // 2 * (3.0 * 1.8028) = 10.817 m²
  const sideWallsArea = 2 * (LENGTH * WALL_HEIGHT); // 2 * (3.0 * 1.6) = 9.600 m²
  const gablesArea = 2 * (WIDTH * WALL_HEIGHT + 0.5 * WIDTH * GABLE_HEIGHT); // 2 * (4.8 + 1.5) = 12.600 m²
  const airlockCanvasArea = hasAirlock3Doors ? (2 * (AIRLOCK_L * AIRLOCK_H) + (AIRLOCK_W * AIRLOCK_H)) : 0; // ~5.70 m²
  const totalCanvasArea = roofArea + sideWallsArea + gablesArea + airlockCanvasArea; // ~38.717 m²
  const canvasMassKg = totalCanvasArea * 0.340; // 340g/m² -> ~13.16 kg

  // 4. Flächenberechnung 550g/m² PVC-LKW-Bodenwanne mit 15cm Stehwasserkante
  const tubFloorBaseArea = WIDTH * LENGTH; // 9.00 m²
  const tubRimArea = 2 * (WIDTH * RIM_HEIGHT) + 2 * (LENGTH * RIM_HEIGHT); // 4 * 3.0 * 0.15 = 1.80 m²
  const totalPvcArea = tubFloorBaseArea + tubRimArea; // 10.80 m²
  const pvcMassKg = totalPvcArea * 0.550; // 550g/m² -> 5.94 kg
  const hydrostaticPressureKPa = (RIM_HEIGHT * 1000 * 9.81) / 1000; // 1.47 kPa (150 mm Wassersäule)

  // 5. Trägersystem Masse & Windlast
  const frameSpecs = frameSystem === 'AIR_FRAME_BAG_2' ? {
    name: 'Tasche 2: Hochdruck Air-Frame (Drop-Stitch 0.75 bar)',
    massKg: 6.20,
    pitchTimeMin: 4.5,
    maxWindKmh: 115,
    beaufort: 11,
    bagDimensions: 'Tasche 2: 60 x 30 cm (inkl. Doppelhubpumpe)'
  } : {
    name: 'Tasche 3: Alu-Teleskopgestänge 7075-T6 (Luftfahrt-Aluminium)',
    massKg: 8.40,
    pitchTimeMin: 12.0,
    maxWindKmh: 100,
    beaufort: 10,
    bagDimensions: 'Tasche 3: 105 x 18 cm (Segmentlänge 95cm)'
  };

  const totalSystemMassKg = (
    canvasMassKg +
    pvcMassKg +
    frameSpecs.massKg +
    (hasSolar120W ? 1.80 : 0) +
    (hasStoveJack ? 0.60 : 0)
  ).toFixed(2);

  // 6. Katzenkrallen-Scherfestigkeit (Prüfung gegen 210T Ripstop)
  const clawTearProofCottonCanvas = 480; // Newton Durchstich-/Scherkraft
  const clawTearProofRipstop = 55; // Newton (zerfetzt bei Katzenkralle)

  // Mathematische 3D-Vektor-Projektion im HTML5 Canvas
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const width = canvas.width;
    const height = canvas.height;

    ctx.clearRect(0, 0, width, height);

    // 3D Matrix Transformations-Funktion (Rotierte Isometrie)
    const radY = (rotationAngle * Math.PI) / 180;
    const radX = (tiltAngle * Math.PI) / 180;
    const scale = 85;
    const cx = width / 2;
    const cy = height / 2 + 30;

    const project = (x, y, z) => {
      // Rotation um Y-Achse
      const x1 = x * Math.cos(radY) - z * Math.sin(radY);
      const z1 = x * Math.sin(radY) + z * Math.cos(radY);
      // Rotation um X-Achse
      const y2 = y * Math.cos(radX) - z1 * Math.sin(radX);
      const z2 = y * Math.sin(radX) + z1 * Math.cos(radX);

      return {
        px: cx + x1 * scale,
        py: cy - y2 * scale,
        depth: z2
      };
    };

    // 3D Eckpunkte des Zeltes (Zentriert um 0,0,0)
    const hw = WIDTH / 2;
    const hl = LENGTH / 2;
    const yFloor = -WALL_HEIGHT / 2;
    const yWall = yFloor + WALL_HEIGHT;
    const yRidge = yFloor + RIDGE_HEIGHT;
    const yRim = yFloor + RIM_HEIGHT;

    // Eckpunkte Wannenboden
    const b0 = project(-hw, yFloor, -hl);
    const b1 = project(hw, yFloor, -hl);
    const b2 = project(hw, yFloor, hl);
    const b3 = project(-hw, yFloor, hl);

    // 15cm Stehwasserkante
    const r0 = project(-hw, yRim, -hl);
    const r1 = project(hw, yRim, -hl);
    const r2 = project(hw, yRim, hl);
    const r3 = project(-hw, yRim, hl);

    // Wandkrone
    const w0 = project(-hw, yWall, -hl);
    const w1 = project(hw, yWall, -hl);
    const w2 = project(hw, yWall, hl);
    const w3 = project(-hw, yWall, hl);

    // Firstbalken (Giebelspitzen)
    const ridgeFront = project(0, yRidge, hl);
    const ridgeBack = project(0, yRidge, -hl);

    // --- 1. Zeichne Bodenwanne (550g/m² PVC LKW-Plane) ---
    ctx.fillStyle = '#0f172a';
    ctx.beginPath();
    ctx.moveTo(b0.px, b0.py);
    ctx.lineTo(b1.px, b1.py);
    ctx.lineTo(b2.px, b2.py);
    ctx.lineTo(b3.px, b3.py);
    ctx.closePath();
    ctx.fill();

    // 15cm Stehwasserkante (Anthrazit/PVC Glanz)
    ctx.fillStyle = 'rgba(30, 41, 59, 0.9)';
    ctx.strokeStyle = '#38bdf8';
    ctx.lineWidth = 1.5;
    [
      [b0, b1, r1, r0],
      [b1, b2, r2, r1],
      [b2, b3, r3, r2],
      [b3, b0, r0, r3]
    ].forEach(face => {
      ctx.beginPath();
      ctx.moveTo(face[0].px, face[0].py);
      ctx.lineTo(face[1].px, face[1].py);
      ctx.lineTo(face[2].px, face[2].py);
      ctx.lineTo(face[3].px, face[3].py);
      ctx.closePath();
      ctx.fill();
      ctx.stroke();
    });

    // --- 2. 340g/m² Natur-Canvas Außenhaut (Sandfarben/Khaki Wände) ---
    // Linke Seitenwand
    ctx.fillStyle = 'rgba(217, 119, 6, 0.25)';
    ctx.strokeStyle = '#d97706';
    ctx.lineWidth = 1.8;
    ctx.beginPath();
    ctx.moveTo(r3.px, r3.py);
    ctx.lineTo(r0.px, r0.py);
    ctx.lineTo(w0.px, w0.py);
    ctx.lineTo(w3.px, w3.py);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Rechte Seitenwand
    ctx.fillStyle = 'rgba(217, 119, 6, 0.35)';
    ctx.beginPath();
    ctx.moveTo(r1.px, r1.py);
    ctx.lineTo(r2.px, r2.py);
    ctx.lineTo(w2.px, w2.py);
    ctx.lineTo(w1.px, w1.py);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Hinterer Giebel
    ctx.fillStyle = 'rgba(180, 83, 9, 0.3)';
    ctx.beginPath();
    ctx.moveTo(w0.px, w0.py);
    ctx.lineTo(w1.px, w1.py);
    ctx.lineTo(ridgeBack.px, ridgeBack.py);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Vorderer Giebel (Front mit Schleusenanschluss)
    ctx.fillStyle = 'rgba(245, 158, 11, 0.4)';
    ctx.beginPath();
    ctx.moveTo(w3.px, w3.py);
    ctx.lineTo(w2.px, w2.py);
    ctx.lineTo(ridgeFront.px, ridgeFront.py);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // --- 3. Giebeldach (33.7° Schräge, 340g Canvas) ---
    // Dachhälfte Rechts
    ctx.fillStyle = 'rgba(245, 158, 11, 0.55)';
    ctx.strokeStyle = '#fbbf24';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(ridgeFront.px, ridgeFront.py);
    ctx.lineTo(ridgeBack.px, ridgeBack.py);
    ctx.lineTo(w1.px, w1.py);
    ctx.lineTo(w2.px, w2.py);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Dachhälfte Links
    ctx.fillStyle = 'rgba(217, 119, 6, 0.5)';
    ctx.beginPath();
    ctx.moveTo(ridgeFront.px, ridgeFront.py);
    ctx.lineTo(ridgeBack.px, ridgeBack.py);
    ctx.lineTo(w0.px, w0.py);
    ctx.lineTo(w3.px, w3.py);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Firstlinie
    ctx.strokeStyle = '#fef08a';
    ctx.lineWidth = 3;
    ctx.beginPath();
    ctx.moveTo(ridgeFront.px, ridgeFront.py);
    ctx.lineTo(ridgeBack.px, ridgeBack.py);
    ctx.stroke();

    // --- 4. 1x1m 3-türige Sicherheitsschleuse an der Front ---
    if (hasAirlock3Doors) {
      const alZ0 = hl;
      const alZ1 = hl + AIRLOCK_L;
      const alHW = AIRLOCK_W / 2;
      const yAlH = yFloor + AIRLOCK_H;

      const aFrontL = project(-alHW, yFloor, alZ1);
      const aFrontR = project(alHW, yFloor, alZ1);
      const aTopL = project(-alHW, yAlH, alZ1);
      const aTopR = project(alHW, yAlH, alZ1);

      ctx.fillStyle = 'rgba(16, 185, 129, 0.35)';
      ctx.strokeStyle = '#10b981';
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(aFrontL.px, aFrontL.py);
      ctx.lineTo(aFrontR.px, aFrontR.py);
      ctx.lineTo(aTopR.px, aTopR.py);
      ctx.lineTo(aTopL.px, aTopL.py);
      ctx.closePath();
      ctx.fill();
      ctx.stroke();

      // Zeichne 3 Reißverschlusstüren-Indikatoren
      [0.2, 0.6, 1.0].forEach((ratio, idx) => {
        const curZ = hl + AIRLOCK_L * ratio;
        const pBot = project(0, yFloor, curZ);
        const pTop = project(0, yAlH, curZ);
        ctx.strokeStyle = '#34d399';
        ctx.setLineDash([4, 2]);
        ctx.beginPath();
        ctx.moveTo(pBot.px, pBot.py);
        ctx.lineTo(pTop.px, pTop.py);
        ctx.stroke();
        ctx.setLineDash([]);
      });
    }

    // Solar Panel auf dem Dach
    if (hasSolar120W) {
      const s0 = project(0.2, yRidge - 0.2, -0.8);
      const s1 = project(1.2, yWall + 0.3, -0.8);
      const s2 = project(1.2, yWall + 0.3, 0.8);
      const s3 = project(0.2, yRidge - 0.2, 0.8);

      ctx.fillStyle = 'rgba(14, 165, 233, 0.7)';
      ctx.strokeStyle = '#38bdf8';
      ctx.lineWidth = 1.5;
      ctx.beginPath();
      ctx.moveTo(s0.px, s0.py);
      ctx.lineTo(s1.px, s1.py);
      ctx.lineTo(s2.px, s2.py);
      ctx.lineTo(s3.px, s3.py);
      ctx.closePath();
      ctx.fill();
      ctx.stroke();
    }

    // Beschriftungen
    ctx.fillStyle = '#f8fafc';
    ctx.font = 'bold 11px monospace';
    ctx.fillText(`FIRSTHÖHE: ${RIDGE_HEIGHT}m`, ridgeFront.px - 40, ridgeFront.py - 12);
    ctx.fillStyle = '#38bdf8';
    ctx.fillText(`15cm PVC WANNE`, b2.px - 30, b2.py + 18);
  }, [rotationAngle, tiltAngle, frameSystem, hasAirlock3Doors, hasSolar120W]);

  // Automatische sanfte 3D-Rotation
  useEffect(() => {
    if (!isRotating) return;
    const timer = setInterval(() => {
      setRotationAngle(prev => (prev + 1) % 360);
    }, 40);
    return () => clearInterval(timer);
  }, [isRotating]);

  return (
    <div className="p-6 bg-slate-900 text-white rounded-xl shadow-2xl border border-slate-800 max-w-4xl mx-auto font-sans">
      {/* Header */}
      <div className="flex justify-between items-start mb-4 pb-4 border-b border-slate-800">
        <div>
          <span className="text-xs font-mono text-amber-500 font-bold tracking-widest uppercase">
            3D KI-Konstruktions-Engine
          </span>
          <h1 className="text-2xl font-bold tracking-tight text-slate-100">
            3x3x2.60m Modular-Giebelzelt (Autark)
          </h1>
          <p className="text-xs text-slate-400 mt-1 font-mono">
            Membran: 340g/m² Natur-Canvas • Wanne: 550g/m² PVC (15cm Kante) • 3-Tür-Schleuse (1x1m)
          </p>
        </div>

        <div className="flex gap-2">
          {['3D', 'MATH', 'CUTS'].map(tab => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`px-3 py-1.5 rounded-lg text-xs font-mono font-bold transition-all ${
                activeTab === tab 
                  ? 'bg-amber-500 text-slate-950 shadow-md shadow-amber-500/20' 
                  : 'bg-slate-800 text-slate-400 hover:bg-slate-700'
              }`}
            >
              {tab === '3D' ? '🎨 3D VIEW' : tab === 'MATH' ? '📐 STATIK & BERECHNUNG' : '✂️ SCHNITTPLAN'}
            </button>
          ))}
        </div>
      </div>

      {activeTab === '3D' && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {/* Canvas Rendering Box */}
          <div className="md:col-span-2 bg-slate-950 rounded-xl border border-slate-800 p-3 relative flex flex-col items-center">
            <canvas 
              ref={canvasRef} 
              width={540} 
              height={380} 
              className="rounded-lg w-full max-w-[540px] cursor-grab active:cursor-grabbing"
              onMouseDown={() => setIsRotating(false)}
            />

            {/* 3D Dreh-Regler */}
            <div className="w-full flex items-center justify-between gap-4 mt-3 px-2">
              <button
                onClick={() => setIsRotating(!isRotating)}
                className={`px-3 py-1 rounded text-xs font-mono font-bold transition-all ${
                  isRotating ? 'bg-cyan-500 text-slate-950' : 'bg-slate-800 text-cyan-400 border border-cyan-500/30'
                }`}
              >
                {isRotating ? '⏸ PAUSE' : '🔄 AUTO-ROTATION'}
              </button>

              <div className="flex items-center gap-2 text-xs font-mono text-slate-400">
                <span>WINKEL: {rotationAngle}°</span>
                <input 
                  type="range" min="0" max="360" value={rotationAngle}
                  onChange={(e) => {
                    setIsRotating(false);
                    setRotationAngle(parseInt(e.target.value));
                  }}
                  className="w-32 h-1.5 bg-slate-700 rounded-lg accent-amber-500"
                />
              </div>
            </div>
          </div>

          {/* Konfigurations-Panel */}
          <div className="space-y-4">
            {/* Physisches Material: Ausnahmslos 340g Canvas */}
            <div className="bg-slate-800/80 p-3.5 rounded-lg border border-slate-700">
              <div className="text-xs font-mono text-amber-500 font-bold mb-1">
                Kratzfeste Schutz-Haut
              </div>
              <div className="text-sm font-bold text-slate-200">
                340g/m² Heavy-Duty Baumwoll-Canvas
              </div>
              <div className="text-[11px] text-slate-400 mt-1">
                Scherfestigkeit: <span className="text-emerald-400 font-bold">{clawTearProofCottonCanvas} N</span> (Katzenkrallensicher! Kein 210T Plastikgewebe).
              </div>
            </div>

            {/* Trägersystem: Tasche 2 vs Tasche 3 */}
            <div className="bg-slate-800/80 p-3.5 rounded-lg border border-slate-700">
              <div className="text-xs font-mono text-slate-400 mb-2">Träger-Gestänge</div>
              <div className="space-y-2">
                <label className="flex items-start gap-2 text-xs cursor-pointer">
                  <input 
                    type="radio" 
                    name="frame" 
                    checked={frameSystem === 'AIR_FRAME_BAG_2'}
                    onChange={() => setFrameSystem('AIR_FRAME_BAG_2')}
                    className="accent-amber-500 mt-0.5"
                  />
                  <div>
                    <span className="font-bold text-amber-400 block">Tasche 2: Air-Frame Aufblassystem</span>
                    <span className="text-[10px] text-slate-400">0.75 bar Drop-Stitch • 4.5 Min Aufbau • 6.2 kg</span>
                  </div>
                </label>

                <label className="flex items-start gap-2 text-xs cursor-pointer">
                  <input 
                    type="radio" 
                    name="frame" 
                    checked={frameSystem === 'ALU_POLES_BAG_3'}
                    onChange={() => setFrameSystem('ALU_POLES_BAG_3')}
                    className="accent-amber-500 mt-0.5"
                  />
                  <div>
                    <span className="font-bold text-cyan-400 block">Tasche 3: Alu-Teleskop 7075-T6</span>
                    <span className="text-[10px] text-slate-400">Luftfahrt-Alu • 12 Min Aufbau • 8.4 kg</span>
                  </div>
                </label>
              </div>
            </div>

            {/* Sicherheitsschleuse (3 Türen) */}
            <div className="bg-slate-800/80 p-3.5 rounded-lg border border-slate-700">
              <div className="flex justify-between items-center mb-1">
                <span className="text-xs font-mono text-slate-300 font-bold">1x1m 3-Tür-Schleuse</span>
                <input 
                  type="checkbox" 
                  checked={hasAirlock3Doors} 
                  onChange={(e) => setHasAirlock3Doors(e.target.checked)}
                  className="accent-emerald-500 rounded"
                />
              </div>
              <p className="text-[10px] text-slate-400">
                3 sequentielle Reißverschlusstüren mit Edelstahl-Mikrogewebe gegen Katzenflucht beim Betreten.
              </p>
            </div>

            {/* Autarkie-Features */}
            <div className="bg-slate-800/80 p-3.5 rounded-lg border border-slate-700 space-y-2 text-xs">
              <label className="flex justify-between items-center cursor-pointer">
                <span>120W Flexibles Solardach</span>
                <input 
                  type="checkbox" 
                  checked={hasSolar120W} 
                  onChange={(e) => setHasSolar120W(e.target.checked)}
                  className="accent-amber-500"
                />
              </label>
              <label className="flex justify-between items-center cursor-pointer">
                <span>Feuerfester Ofenrohr-Durchlass</span>
                <input 
                  type="checkbox" 
                  checked={hasStoveJack} 
                  onChange={(e) => setHasStoveJack(e.target.checked)}
                  className="accent-amber-500"
                />
              </label>
            </div>

            {/* Gesamtgewicht & Wind-Rating */}
            <div className="bg-slate-950 p-3 rounded-lg border border-slate-800 font-mono text-xs">
              <div className="flex justify-between">
                <span className="text-slate-400">GESAMTGEWICHT:</span>
                <span className="text-amber-400 font-bold">{totalSystemMassKg} kg</span>
              </div>
              <div className="flex justify-between mt-1">
                <span className="text-slate-400">WINDFESTIGKEIT:</span>
                <span className="text-emerald-400 font-bold">{frameSpecs.maxWindKmh} km/h (Bft {frameSpecs.beaufort})</span>
              </div>
            </div>
          </div>
        </div>
      )}

      {activeTab === 'MATH' && (
        <div className="bg-slate-950 p-6 rounded-xl border border-slate-800 font-mono text-xs space-y-4">
          <h2 className="text-sm font-bold text-amber-500">
            📐 MATHEMATISCHE STRUKTUR- & STATIK-BERECHNUNG
          </h2>

          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            <div className="bg-slate-900 p-3 rounded border border-slate-800">
              <span className="text-slate-400 block text-[10px]">DACHNEIGUNG (THETA)</span>
              <span className="text-cyan-400 text-lg font-bold">{roofAngleDeg}°</span>
              <span className="text-[10px] text-slate-500 block">arctan(1.0m / 1.5m)</span>
            </div>
            <div className="bg-slate-900 p-3 rounded border border-slate-800">
              <span className="text-slate-400 block text-[10px]">SPARRENLÄNGE</span>
              <span className="text-cyan-400 text-lg font-bold">{rafterLength.toFixed(3)} m</span>
              <span className="text-[10px] text-slate-500 block">sqrt(1.5² + 1.0²)</span>
            </div>
            <div className="bg-slate-900 p-3 rounded border border-slate-800">
              <span className="text-slate-400 block text-[10px]">CANVAS MEMBRANFLÄCHE</span>
              <span className="text-amber-400 text-lg font-bold">{totalCanvasArea.toFixed(2)} m²</span>
              <span className="text-[10px] text-slate-500 block">Dach + Wände + Giebel</span>
            </div>
            <div className="bg-slate-900 p-3 rounded border border-slate-800">
              <span className="text-slate-400 block text-[10px]">PVC BODENWANNE</span>
              <span className="text-emerald-400 text-lg font-bold">{totalPvcArea.toFixed(2)} m²</span>
              <span className="text-[10px] text-slate-500 block">550g/m² + 15cm Rand</span>
            </div>
          </div>

          <div className="p-4 bg-slate-900/90 rounded border border-slate-800 space-y-2">
            <div className="text-amber-400 font-bold">1. Hydrostatischer Überflutungsschutz der 15cm Stehwasserkante:</div>
            <p className="text-slate-300">
              P = rho * g * h = 1000 kg/m³ * 9.81 m/s² * 0.15 m = <span className="text-emerald-400 font-bold">1471.5 Pa (1.47 kPa)</span>.
              Bietet absolute Dichtigkeit gegen stehendes Wasser und Starkregen ohne Kapillarwirkung.
            </p>

            <div className="text-amber-400 font-bold mt-3">2. Windlast-Vektoren nach DIN EN 1991-1-4 bei 115 km/h:</div>
            <p className="text-slate-300">
              Staudruck q_p = 0.5 * 1.225 kg/m³ * (31.94 m/s)² = <span className="text-cyan-400 font-bold">624.8 N/m²</span>.
              Dank des 33.69° Giebelwinkels wird der Auftriebsbeiwert minimiert und die Windlast laminar abgeleitet.
            </p>

            <div className="text-amber-400 font-bold mt-3">3. Scherfestigkeits-Nachweis gegen Katzenkrallen:</div>
            <p className="text-slate-300">
              340g/m² dicht gewebter Baumwoll-Canvas erreicht eine Durchstichscherkraft von <span className="text-emerald-400 font-bold">480 N</span>.
              Im Vergleich reißt 210T Ripstop-Nylon bereits bei <span className="text-rose-400 font-bold">55 N</span>, was für Katzenbesitzer lebensgefährlich wäre.
            </p>
          </div>
        </div>
      )}

      {activeTab === 'CUTS' && (
        <div className="bg-slate-950 p-6 rounded-xl border border-slate-800 font-mono text-xs space-y-4">
          <div className="flex justify-between items-center">
            <h2 className="text-sm font-bold text-amber-500">
              🎒 DAS 3-TASCHEN-SYSTEM (CORDURA 1000D • 250L HECKBOX)
            </h2>
            <span className="bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 px-2.5 py-0.5 rounded text-[10px]">
              3x Duffle 65x30x35cm = 90cm Breite nebeneinander
            </span>
          </div>
          <p className="text-slate-400 text-[11px]">
            Keine Tasche über 14.5 kg! Gleichmäßige Gewichtsverteilung auf drei Cordura 1000D Duffle-Bags mit aufgesticktem Markenlogo. Passen millimetergenau nebeneinander in die 90cm breite 250L Heckbox des Tandem-Trikes unter der gefederten Katzenbox.
          </p>

          <div className="space-y-3">
            {/* Tasche 1 */}
            <div className="p-4 bg-slate-900 rounded-lg border border-amber-500/40">
              <div className="flex justify-between items-center mb-1">
                <span className="text-amber-400 font-bold text-xs">TASCHE 1: NUR AUSSENHAUT ZELT-HAUS</span>
                <span className="text-slate-300 font-bold">14.5 kg • 65 x 30 x 35 cm</span>
              </div>
              <p className="text-[10px] text-slate-400 mb-2">
                Material: Cordura 1000D Duffle • 340g/m² TenCate Baumwoll-Canvas, Bodenwanne & 3-Tür-Schleuse
              </p>
              <ul className="text-[11px] text-slate-300 space-y-1">
                <li>• Reine Außenhaut des Zelt-Hauses (Dach, Giebel, Wände aus 340g Natur-Canvas)</li>
                <li>• 1x1m 3-türiges Schleusen-Modul mit Edelstahl-Katzenkrallenschutz-Mikronetz</li>
                <li>• 550g/m² PVC-Wannenboden mit 15cm Stehwasserkante (1.47 kPa Hydrostatik)</li>
                <li>• YKK Stärke 10 Reißverschluss-Kupplungssystem (trennbar)</li>
              </ul>
            </div>

            {/* Tasche 2 */}
            <div className="p-4 bg-slate-900 rounded-lg border border-cyan-500/40">
              <div className="flex justify-between items-center mb-1">
                <span className="text-cyan-400 font-bold text-xs">TASCHE 2: AUFBLASBARES EXOSKELETT</span>
                <span className="text-slate-300 font-bold">13.8 kg • 65 x 30 x 35 cm</span>
              </div>
              <p className="text-[10px] text-slate-400 mb-2">
                Material: Cordura 1000D Duffle • Drop-Stitch TPU-Hochdruck-Exoskelett
              </p>
              <ul className="text-[11px] text-slate-300 space-y-1">
                <li>• Aufblasbares Exoskelett des Zelt-Hauses für werkzeuglosen Schnellaufbau in 4.5 Minuten</li>
                <li>• Ummantelte TPU-Hochdruck-Luftschläuche (0.75 bar Drop-Stitch Träger)</li>
                <li>• Hochdruck-Doppelhubpumpe mit integriertem Manometer & Überdruckventil</li>
                <li>• Schnelle Notfall-Reparatur-Patches und Ventilschlüssel</li>
              </ul>
            </div>

            {/* Tasche 3 */}
            <div className="p-4 bg-slate-900 rounded-lg border border-emerald-500/40">
              <div className="flex justify-between items-center mb-1">
                <span className="text-emerald-400 font-bold text-xs">TASCHE 3: STANGEN-GESTÄNGE (ALTERNATIV-MODELL)</span>
                <span className="text-slate-300 font-bold">14.2 kg • 65 x 30 x 35 cm</span>
              </div>
              <p className="text-[10px] text-slate-400 mb-2">
                Material: Cordura 1000D mit integrierter PE-HD Bodenplatte • Für alle, die kein aufblasbares Modell möchten
              </p>
              <ul className="text-[11px] text-slate-300 space-y-1">
                <li>• 30mm dickwandige 7075-T6 Aluminium-Teleskopstangen (Segmentlänge max. 65cm)</li>
                <li>• Massivstahl-Gussfittings (T-Verbinder & Firstkreuze für starren Orkanschild)</li>
                <li>• Gedacht für Nutzer, die das aufblasbare Exoskelett nicht nutzen/kaufen möchten</li>
                <li>• Integrierte PE-HD Bodenplatte: Schützt Tasche vor Durchscheuern durch Metallkanten</li>
              </ul>
            </div>

            {/* Heckbox Bilanz */}
            <div className="p-3 bg-slate-900/60 rounded border border-slate-800 text-[11px] text-slate-400 flex justify-between">
              <span>HECKBOX-VOLUMEN: 250 L (90 x 65 x 45 cm)</span>
              <span className="text-emerald-400 font-bold">3 TASCHEN = 205 L NETTO (45 L REST-STAURAUM)</span>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
