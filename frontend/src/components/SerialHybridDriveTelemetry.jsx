import React, { useState, useEffect } from 'react';

/**
 * SerialHybridDriveTelemetry
 * Serieller Hybrid-Antrieb des RFOF-Tandem-Trikes.
 * 
 * ARCHITEKTUR:
 * - Generator: 14-Gang Rohloff Getriebegenerator im Tretlager (mechanisch entkoppelt von Rädern)
 * - Traktion: 12-Gang Pinion MGU (Motor-Gearbox-Unit) am Hinterrad (rein elektrischer Antrieb)
 * - Puffer: 48V LiFePO4 Pack (16S)
 * - Bus: CAN-Bus 2.0B / WebSerial Hardware-Schnittstelle
 */
export default function SerialHybridDriveTelemetry() {
  const [cadenceRpm, setCadenceRpm] = useState(78);
  const [rohloffGear, setRohloffGear] = useState(8);
  const [pinionGear, setPinionGear] = useState(7);
  const [generatorWatts, setGeneratorWatts] = useState(165);
  const [motorWatts, setMotorWatts] = useState(240);
  const [motorTorqueNm, setMotorTorqueNm] = useState(62.5);
  const [speedKmh, setSpeedKmh] = useState(21.4);
  const [hybridMode, setHybridMode] = useState('STEADY_CADENCE'); // 'STEADY_CADENCE', 'DIRECT_BOOST', 'REGEN_DOWNHILL'

  useEffect(() => {
    const timer = setInterval(() => {
      // Simuliert Pedal-Dynamik des Fahrers
      const dCadence = Math.floor(Math.random() * 5) - 2;
      const newCadence = Math.max(50, Math.min(105, cadenceRpm + dCadence));
      setCadenceRpm(newCadence);

      // Generator-Leistung gekoppelt an Rohloff-Gang und Kadenz
      const genW = Math.round(newCadence * (1.8 + (rohloffGear * 0.08)));
      setGeneratorWatts(genW);

      // Pinion MGU Motor-Schubkraft
      const speed = parseFloat((20.0 + (Math.random() * 2.5)).toFixed(1));
      setSpeedKmh(speed);
      setMotorTorqueNm(parseFloat((55.0 + (Math.random() * 15.0)).toFixed(1)));
    }, 400);

    return () => clearInterval(timer);
  }, [cadenceRpm, rohloffGear, pinionGear]);

  return (
    <div className="p-6 bg-slate-900 text-white rounded-xl shadow-2xl border border-slate-800 max-w-2xl mx-auto font-sans">
      <div className="flex justify-between items-center mb-6">
        <div>
          <h2 className="text-xl font-bold tracking-wider text-amber-500">
            ⚡ SERIELLER HYBRID-ANTRIEB
          </h2>
          <p className="text-xs text-slate-400 font-mono mt-0.5">
            Tretlager-Generator entkoppelt • Rein elektrischer Hinterrad-Vortrieb
          </p>
        </div>
        <span className="bg-cyan-500/20 text-cyan-400 border border-cyan-500/30 px-3 py-1 rounded-full text-xs font-mono">
          CAN: 0x32A / 0x11B
        </span>
      </div>

      {/* Dual Core: Rohloff Generator vs Pinion MGU */}
      <div className="grid grid-cols-2 gap-4 mb-6">
        {/* Rohloff Generator (Input) */}
        <div className="bg-slate-800/80 p-4 rounded-lg border border-slate-700">
          <div className="text-xs font-mono text-amber-400 font-bold mb-1">
            TRETLAGER: 14-GANG ROHLOFF
          </div>
          <p className="text-[10px] text-slate-400 mb-3">Mechanisch entkoppelter Generator</p>

          <div className="space-y-3 font-mono">
            <div className="flex justify-between">
              <span className="text-slate-400 text-xs">KADENZ:</span>
              <span className="text-amber-400 font-bold">{cadenceRpm} U/min</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400 text-xs">GEN-LEISTUNG:</span>
              <span className="text-emerald-400 font-bold">+{generatorWatts} W</span>
            </div>
            <div className="flex justify-between items-center pt-2 border-t border-slate-700/60">
              <span className="text-slate-400 text-xs">ROHLOFF GANG:</span>
              <select 
                value={rohloffGear} 
                onChange={(e) => setRohloffGear(parseInt(e.target.value))}
                className="bg-slate-900 text-amber-400 text-xs rounded px-2 py-1 border border-slate-700 font-bold"
              >
                {[...Array(14)].map((_, i) => (
                  <option key={i+1} value={i+1}>Gang {i+1}</option>
                ))}
              </select>
            </div>
          </div>
        </div>

        {/* Pinion MGU Hinterradmotor (Output) */}
        <div className="bg-slate-800/80 p-4 rounded-lg border border-slate-700">
          <div className="text-xs font-mono text-cyan-400 font-bold mb-1">
            HINTERRAD: 12-GANG PINION MGU
          </div>
          <p className="text-[10px] text-slate-400 mb-3">Rein elektrischer Reifenantrieb</p>

          <div className="space-y-3 font-mono">
            <div className="flex justify-between">
              <span className="text-slate-400 text-xs">GESCHWINDIGKEIT:</span>
              <span className="text-cyan-400 font-bold">{speedKmh} km/h</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400 text-xs">DREHMOMENT:</span>
              <span className="text-amber-400 font-bold">{motorTorqueNm} Nm</span>
            </div>
            <div className="flex justify-between items-center pt-2 border-t border-slate-700/60">
              <span className="text-slate-400 text-xs">PINION GANG:</span>
              <select 
                value={pinionGear} 
                onChange={(e) => setPinionGear(parseInt(e.target.value))}
                className="bg-slate-900 text-cyan-400 text-xs rounded px-2 py-1 border border-slate-700 font-bold"
              >
                {[...Array(12)].map((_, i) => (
                  <option key={i+1} value={i+1}>Gang {i+1}</option>
                ))}
              </select>
            </div>
          </div>
        </div>
      </div>

      {/* Leistungsbilanz & 48V Fluss */}
      <div className="bg-slate-800/80 p-4 rounded-lg border border-slate-700 mb-4 font-mono text-xs">
        <div className="flex justify-between mb-2">
          <span className="text-slate-300">ENERGIEBILANZ (48V LiFePO4 NETTO):</span>
          <span className={generatorWatts >= motorWatts ? "text-emerald-400 font-bold" : "text-amber-400 font-bold"}>
            {generatorWatts - motorWatts > 0 ? `+${generatorWatts - motorWatts}` : generatorWatts - motorWatts} W
          </span>
        </div>
        <div className="w-full bg-slate-700 h-2 rounded-full overflow-hidden">
          <div 
            className="bg-emerald-400 h-full" 
            style={{ width: `${Math.min(100, (generatorWatts / motorWatts) * 100)}%` }}
          ></div>
        </div>
        <div className="flex justify-between text-[10px] text-slate-500 mt-1">
          <span>0% AUTARKIE</span>
          <span>100% DIREKTÜBERTRAGUNG</span>
        </div>
      </div>

      {/* Fahrmodi */}
      <div className="grid grid-cols-3 gap-2 text-xs font-mono">
        {[
          { id: 'STEADY_CADENCE', label: 'KONSTANT-KADENZ' },
          { id: 'DIRECT_BOOST', label: 'BERG-BOOST' },
          { id: 'REGEN_DOWNHILL', label: 'REKUPERATION' }
        ].map(m => (
          <button
            key={m.id}
            onClick={() => setHybridMode(m.id)}
            className={`p-2 rounded text-center transition-all ${
              hybridMode === m.id 
                ? 'bg-amber-500 text-slate-950 font-bold' 
                : 'bg-slate-800 text-slate-300 hover:bg-slate-700'
            }`}
          >
            {m.label}
          </button>
        ))}
      </div>
    </div>
  );
}
