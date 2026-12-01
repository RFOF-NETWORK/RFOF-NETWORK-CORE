import React, { useState } from 'react';
import TentConstructor3D from './TentConstructor3D';
import CatBoxClimateControl from './CatBoxClimateControl';
import SerialHybridDriveTelemetry from './SerialHybridDriveTelemetry';

/**
 * Web3Dashboard (RFOF-NETWORK Cockpit)
 * Vollständig responsive Web3-Desktop/Tablet-Oberfläche.
 * Läuft im Browser auf Laptops, Tablets oder im 3x3 Zelt.
 */
export default function Web3Dashboard() {
  const [activeTab, setActiveTab] = useState('TENT_3D'); // 'TENT_3D', 'CATBOX', 'TRIKE_HYBRID', 'MARKETPLACE'

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex flex-col font-sans">
      {/* Top Navbar */}
      <header className="bg-slate-900 border-b border-slate-800 px-6 py-4 flex flex-wrap justify-between items-center gap-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-amber-500 to-amber-300 flex items-center justify-center font-black text-slate-950 text-xl shadow-lg shadow-amber-500/20">
            R
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="font-black text-lg tracking-wider text-slate-100">RFOF-NETWORK</span>
              <span className="text-[10px] bg-amber-500/20 text-amber-400 border border-amber-500/40 px-2 py-0.5 rounded font-mono font-bold">
                FIRST-IN ADMIN
              </span>
            </div>
            <p className="text-xs text-slate-400 font-mono">
              Autarkes Peer-to-Peer Ökosystem • 3x3 Zelt • Tandem-Trike
            </p>
          </div>
        </div>

        {/* Cockpit Nav Tabs */}
        <nav className="flex items-center gap-1 bg-slate-950 p-1.5 rounded-xl border border-slate-800 font-mono text-xs">
          {[
            { id: 'TENT_3D', label: '⛺ 3D ZELT (CANVAS 340g)' },
            { id: 'CATBOX', label: '🐱 KATZENBOX (CAN-BUS)' },
            { id: 'TRIKE_HYBRID', label: '⚡ SERIELLER HYBRID' },
            { id: 'MARKETPLACE', label: '⚖️ P2P 90/10 SPLIT' }
          ].map(tab => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`px-3 py-2 rounded-lg font-bold transition-all ${
                activeTab === tab.id
                  ? 'bg-amber-500 text-slate-950 shadow-md shadow-amber-500/20'
                  : 'text-slate-400 hover:text-slate-200 hover:bg-slate-900'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </nav>
      </header>

      {/* Main Content Area */}
      <main className="flex-1 p-6 max-w-7xl w-full mx-auto">
        {activeTab === 'TENT_3D' && (
          <div className="space-y-6">
            <TentConstructor3D />
          </div>
        )}

        {activeTab === 'CATBOX' && (
          <div className="space-y-6">
            <CatBoxClimateControl />
          </div>
        )}

        {activeTab === 'TRIKE_HYBRID' && (
          <div className="space-y-6">
            <SerialHybridDriveTelemetry />
          </div>
        )}

        {activeTab === 'MARKETPLACE' && (
          <div className="p-6 bg-slate-900 text-white rounded-xl shadow-2xl border border-slate-800 max-w-2xl mx-auto font-mono text-xs">
            <h2 className="text-xl font-bold tracking-wider text-amber-500 mb-2">
              ⚖️ P2P SMART CONTRACT MARKTPLATZ (90/10 SPLIT)
            </h2>
            <p className="text-slate-400 mb-4">
              Treuhandlose Direktüberweisung: 90% an Verkäufer, 10% in den MTK-Liquiditätspool.
            </p>
            <div className="p-4 bg-slate-950 rounded-lg border border-slate-800 space-y-2">
              <div className="flex justify-between">
                <span className="text-slate-400">BEISPIELTRANSAKTION:</span>
                <span className="text-slate-200">1.000 USDT</span>
              </div>
              <div className="flex justify-between text-emerald-400 font-bold">
                <span>90% DIREKT AN VERKÄUFER:</span>
                <span>+900 USDT (Keine Verwahrung)</span>
              </div>
              <div className="flex justify-between text-amber-400 font-bold">
                <span>10% MTK LIQUIDITÄTSPOOL:</span>
                <span>+100 USDT (Preisbindung steigt)</span>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
