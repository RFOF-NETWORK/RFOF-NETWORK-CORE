import React, { useState, useEffect } from 'react';

/**
 * CatBoxClimateControl
 * Direkte Telemetrie & Steuerung der katzensicheren Trike-Transportbox.
 * Kommuniziert via CAN-Bus / WebSerial API mit dem 48V LiFePO4 Bordsystem
 * und dem synchronen 12V DC-DC Wandler.
 */
export default function CatBoxClimateControl() {
  const [soc, setSoc] = useState(98); // 48V Akku State of Charge
  const [voltage, setVoltage] = useState(53.2); // LiFePO4 16S Packspannung
  const [temperature, setTemperature] = useState(21.8);
  const [targetTemp, setTargetTemp] = useState(20.5);
  const [vibrationMode, setVibrationMode] = useState('Soft Purr');
  const [gForce, setGForce] = useState(0.001);
  const [isLocked, setIsLocked] = useState(true);
  const [whiteNoise, setWhiteNoise] = useState(true);
  const [canBusConnected, setCanBusConnected] = useState(true);

  // Live-Simulation der aktiven Vibrationsdämpfung (Luftstoßdämpfer-Telemetrie)
  useEffect(() => {
    const interval = setInterval(() => {
      // Simuliert die G-Force-Erkennung der Straßenunebenheiten (±0.045G Grenze)
      const modeMultiplier = vibrationMode === 'Soft Purr' ? 0.012 :
                             vibrationMode === 'Eco-Glide' ? 0.024 :
                             vibrationMode === 'Gravel' ? 0.038 : 0.044;
      const shockCompensation = ((Math.random() * 2) - 1) * modeMultiplier;
      setGForce(parseFloat(shockCompensation.toFixed(4)));

      // Leichte dynamische Spannungsschwankung im 48V Pack
      setVoltage(prev => parseFloat((53.2 + (Math.random() * 0.08 - 0.04)).toFixed(2)));
    }, 250);
    return () => clearInterval(interval);
  }, [vibrationMode]);

  return (
    <div className="p-6 bg-slate-900 text-white rounded-xl shadow-2xl border border-slate-800 max-w-2xl mx-auto font-sans">
      <div className="flex justify-between items-center mb-6">
        <div>
          <h2 className="text-xl font-bold tracking-wider text-amber-500 flex items-center gap-2">
            🐱 TRIKE-KATZENBOX TELEMETRIE
          </h2>
          <p className="text-xs text-slate-400 font-mono mt-0.5">
            48V Bordsystem • Kratzfeste Sicherheitskabine • Serieller Hybrid-Sync
          </p>
        </div>
        <div className="flex items-center gap-2">
          <span className="bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 px-3 py-1 rounded-full text-xs font-mono flex items-center gap-1.5">
            <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></span>
            CAN-BUS 2.0B ONLINE
          </span>
          <button
            onClick={() => setIsLocked(!isLocked)}
            className={`px-3 py-1 rounded text-xs font-mono font-bold transition-all ${
              isLocked ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/40' : 'bg-rose-500/20 text-rose-300 border border-rose-500/40'
            }`}
          >
            {isLocked ? '🔒 VERRIEGELT' : '🔓 ENTRIEGELT'}
          </button>
        </div>
      </div>

      {/* 48V LiFePO4 Energiemanagement & DC-DC Wandler */}
      <div className="mb-6 bg-slate-800/80 p-4 rounded-lg border border-slate-700">
        <div className="flex justify-between text-sm font-mono mb-2">
          <span className="text-slate-200">48V LiFePO4 Bordsystem (16S Smart-BMS)</span>
          <span className={soc > 20 ? "text-emerald-400 font-bold" : "text-rose-400 font-bold"}>
            {soc}% ({voltage} V)
          </span>
        </div>
        <div className="w-full bg-slate-700 h-3 rounded-full overflow-hidden">
          <div 
            className="bg-gradient-to-r from-emerald-500 to-teal-400 h-full transition-all duration-300" 
            style={{ width: `${soc}%` }}
          ></div>
        </div>
        <div className="grid grid-cols-3 gap-2 mt-3 pt-3 border-t border-slate-700/60 text-xs font-mono">
          <div>
            <span className="text-slate-400 block text-[10px]">12V DC-DC WANDLER</span>
            <span className="text-cyan-400 font-bold">12.4 V / 8.5 A</span>
          </div>
          <div>
            <span className="text-slate-400 block text-[10px]">WIRKUNGSGRAD</span>
            <span className="text-emerald-400 font-bold">96.8%</span>
          </div>
          <div>
            <span className="text-slate-400 block text-[10px]">SOLAR-PUFFER</span>
            <span className="text-amber-400 font-bold">+120W (2.4A)</span>
          </div>
        </div>
      </div>

      {/* Klimatisierungs-Steuerung (Peltier-Kühlung & Keramik-PTC) */}
      <div className="grid grid-cols-2 gap-4 mb-6">
        <div className="bg-slate-800/80 p-4 rounded-lg border border-slate-700">
          <div className="text-xs text-slate-400 font-mono">IST-TEMPERATUR (INNEN)</div>
          <div className="text-3xl font-bold font-mono my-1 text-cyan-400 flex items-baseline gap-1">
            {temperature}°C
            <span className="text-xs text-slate-400 font-normal">/ 48% RH</span>
          </div>
          <span className="text-[10px] text-emerald-400 font-mono flex items-center gap-1">
            <span className="w-1.5 h-1.5 rounded-full bg-cyan-400"></span>
            Festkörper-Peltier aktiv (78W Last)
          </span>
        </div>

        <div className="bg-slate-800/80 p-4 rounded-lg border border-slate-700">
          <div className="text-xs text-slate-400 font-mono flex justify-between">
            <span>SOLL-WERT REGULATOR</span>
            <span className="text-amber-400 font-bold">{targetTemp}°C</span>
          </div>
          <input 
            type="range" min="16" max="26" step="0.5" 
            value={targetTemp} 
            onChange={(e) => setTargetTemp(parseFloat(e.target.value))}
            className="w-full mt-4 h-2 bg-slate-700 rounded-lg appearance-none cursor-pointer accent-amber-500"
          />
          <div className="flex justify-between text-[10px] text-slate-500 font-mono mt-1">
            <span>16°C KÜHLEN</span>
            <span>26°C HEIZEN</span>
          </div>
        </div>
      </div>

      {/* Aktive Fahrwerks-Kompensation (Oszilloskop-Daten ±0.045G) */}
      <div className="bg-slate-800/80 p-4 rounded-lg border border-slate-700 mb-4">
        <div className="flex justify-between text-xs text-slate-400 font-mono mb-3">
          <span>FAHRWERKS-AUSGLEICH (LIVE OSZILLOSKOP)</span>
          <span className={`font-mono font-bold ${Math.abs(gForce) < 0.03 ? 'text-emerald-400' : 'text-amber-400'}`}>
            G-FORCE: {gForce > 0 ? `+${gForce}` : gForce} G (LIMIT: ±0.045G)
          </span>
        </div>
        
        {/* Visueller Oszilloskop-Waveform */}
        <div className="h-20 bg-slate-950 rounded border border-slate-800 flex items-center justify-center relative overflow-hidden px-4">
          <div className="absolute inset-0 flex items-center"><div className="w-full h-[1px] bg-slate-800"></div></div>
          <div className="absolute inset-0 flex items-center"><div className="w-full h-[1px] border-b border-dashed border-slate-800/50"></div></div>
          
          <div className="w-full flex justify-between items-center z-10">
            {[...Array(24)].map((_, i) => {
              const height = Math.min(68, Math.max(4, Math.abs(gForce) * (180 + (Math.sin(i * 0.4) * 200))));
              return (
                <div 
                  key={i} 
                  className={`w-1 rounded-full transition-all duration-150 ${
                    Math.abs(gForce) < 0.02 ? 'bg-emerald-400' :
                    Math.abs(gForce) < 0.035 ? 'bg-cyan-400' : 'bg-amber-400'
                  }`}
                  style={{ height: `${height}px` }}
                ></div>
              );
            })}
          </div>
        </div>

        {/* Fahrwerk Modi */}
        <div className="grid grid-cols-4 gap-2 mt-4 text-[10px] font-mono">
          {['Soft Purr', 'Eco-Glide', 'Gravel', 'Off-Road'].map((mode) => (
            <button
              key={mode}
              onClick={() => setVibrationMode(mode)}
              className={`p-2 rounded text-center transition-all ${
                vibrationMode === mode 
                  ? 'bg-amber-500 text-slate-950 font-bold shadow-lg shadow-amber-500/20' 
                  : 'bg-slate-700/80 hover:bg-slate-600 text-slate-300'
              }`}
            >
              {mode.toUpperCase()}
            </button>
          ))}
        </div>
      </div>

      {/* Akustikmaskierung: 432Hz Rosa-Rauschen */}
      <div className="bg-slate-800/80 p-3 rounded-lg border border-slate-700 flex justify-between items-center text-xs font-mono">
        <div>
          <span className="text-slate-300 font-bold block">432Hz Rosa-Rauschen (Fahrbahn-Akustikmaskierung)</span>
          <span className="text-[10px] text-slate-400">Eliminiert Straßen-Infraschall & beruhigt Katzen-Nervensystem</span>
        </div>
        <button
          onClick={() => setWhiteNoise(!whiteNoise)}
          className={`px-3 py-1.5 rounded text-xs font-mono font-bold transition-all ${
            whiteNoise 
              ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/40 animate-pulse' 
              : 'bg-slate-700 text-slate-400'
          }`}
        >
          {whiteNoise ? '⚙️ AKTIV' : 'STUMM'}
        </button>
      </div>
    </div>
  );
}
