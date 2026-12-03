import React, { useMemo, useState } from "react";
import { useCommercial } from "@/contexts/CommercialContext";
import { useAuth } from "@/contexts/AuthContext";
import { useCatalog } from "@/hooks/useCatalog";
import { QuoteItem } from "@/types/commercial";
import { formatPrice } from "@/utils/currency";

interface QuoteCreationFormProps {
  onBack: () => void;
  onSuccess: () => void;
}

interface ServiceTemplateOption {
  id: string;
  code: string;
  label: string;
  defaultDetail: string;
  defaultPrice: number;
  category: string;
}

const SERVICE_TEMPLATES: ServiceTemplateOption[] = [
  {
    id: "TDA",
    code: "SRV-TAB-02",
    label: "Mantención y Balanceo de Tableros TDA",
    defaultDetail: "Mantención preventiva, reapriete de bornes, termografía y balanceo de cargas en tablero general.",
    defaultPrice: 64990,
    category: "Tableros & Potencia",
  },
  {
    id: "TE1",
    code: "SRV-SEC-01",
    label: "Normalización Eléctrica y Tramitación TE1 SEC",
    defaultDetail: "Levantamiento eléctrico, corrección de observaciones normativas y declaración TE1 ante SEC.",
    defaultPrice: 189990,
    category: "Certificación SEC",
  },
  {
    id: "EMG",
    code: "SRV-EMG-24",
    label: "Visita Técnica Eléctrica de Emergencia",
    defaultDetail: "Diagnóstico en terreno por corte, falla de protecciones o cortocircuito en circuito crítico.",
    defaultPrice: 34990,
    category: "Emergencias",
  },
  {
    id: "GEN",
    code: "SRV-GEN-01",
    label: "Prueba y Mantención de Grupo Electrógeno",
    defaultDetail: "Inspección de transferencia automática (ATS), batería de arranque, filtros y prueba bajo carga.",
    defaultPrice: 129990,
    category: "Generadores",
  },
  {
    id: "LAV",
    code: "SRV-IND-04",
    label: "Revisión Eléctrica de Equipo Industrial",
    defaultDetail: "Verificación de consumo, protecciones termomagnéticas y aislación de motor o equipo industrial.",
    defaultPrice: 69990,
    category: "Emergencias",
  },
];

const isValidChileanRut = (rut: string): boolean => {
  const cleaned = rut.replace(/[^0-9kK]/g, "");
  return cleaned.length >= 8 && cleaned.length <= 9;
};

export const QuoteCreationForm: React.FC<QuoteCreationFormProps> = ({ onBack, onSuccess }) => {
  const { user } = useAuth();
  const { products } = useCatalog();
  const { communesCoverage, kpis, createQuote } = useCommercial();

  // Bloque 1: Datos del Cliente
  const [clientRut, setClientRut] = useState("60.504.000-8");
  const [clientName, setClientName] = useState("Superintendencia de Servicios Sanitarios (SISS)");
  const [clientEmail, setClientEmail] = useState("contacto@siss.gob.cl");
  const [clientPhone, setClientPhone] = useState("+56 9 8222 1100");
  const [clientAddress, setClientAddress] = useState("Moneda 673, Piso 7");
  const [selectedCommune, setSelectedCommune] = useState("Maipú");

  // Bloque 2: Detalles del Trabajo
  const [selectedTemplate, setSelectedTemplate] = useState(SERVICE_TEMPLATES[0].label);
  const [jobTitle, setJobTitle] = useState(SERVICE_TEMPLATES[0].defaultDetail);
  const [referenceQuote, setReferenceQuote] = useState("#COT-0000008");
  const [isPriorSiteVisitRequired, setIsPriorSiteVisitRequired] = useState(true);
  const [requiresSecOfficialCertification, setRequiresSecOfficialCertification] = useState(true);
  const [notes, setNotes] = useState("Cliente requiere normalización antes de inspección técnica mensual.");

  const [quoteItems, setQuoteItems] = useState<QuoteItem[]>([
    {
      productId: 2,
      code: SERVICE_TEMPLATES[0].code,
      name: SERVICE_TEMPLATES[0].label,
      category: SERVICE_TEMPLATES[0].category,
      quantity: 1,
      unitPrice: SERVICE_TEMPLATES[0].defaultPrice,
      subtotal: SERVICE_TEMPLATES[0].defaultPrice,
      isService: true,
    },
    {
      productId: 7,
      code: "REP-DIF-25",
      name: "Interruptor Diferencial Bipolar 25A 30mA Schneider",
      category: "Repuestos",
      quantity: 2,
      unitPrice: 22990,
      subtotal: 45980,
      isService: false,
    },
  ]);

  // Bloque 3: Profesionales disponibles
  const availableProfessionals = useMemo(() => {
    const base = kpis.sellerPerformances.map((s) => s.sellerName);
    if (user?.fullName && !base.some((name) => name.includes(user.fullName))) {
      return [user.fullName, ...base];
    }
    return base;
  }, [kpis.sellerPerformances, user?.fullName]);

  const [selectedProfessional, setSelectedProfessional] = useState<string>(
    availableProfessionals[0] || "Rodrigo Valenzuela (Maipú / Poniente)"
  );

  const communeInfo = communesCoverage.find((c) => c.commune === selectedCommune);
  const hasCommuneRestriction = !!communeInfo?.zoneRestrictionNotes;

  const quoteSubtotal = quoteItems.reduce((acc, it) => acc + it.subtotal, 0);
  const quoteIva = Math.round(quoteSubtotal * 0.19);
  const quoteTotal = quoteSubtotal + quoteIva;
  const rutValid = isValidChileanRut(clientRut);

  const handleTemplateChange = (templateLabel: string) => {
    setSelectedTemplate(templateLabel);
    const tpl = SERVICE_TEMPLATES.find((t) => t.label === templateLabel);
    if (!tpl) return;

    setJobTitle(tpl.defaultDetail);
    setQuoteItems((prev) => {
      const withoutMainService = prev.filter((it) => !it.isService);
      return [
        {
          productId: Date.now(),
          code: tpl.code,
          name: tpl.label,
          category: tpl.category,
          quantity: 1,
          unitPrice: tpl.defaultPrice,
          subtotal: tpl.defaultPrice,
          isService: true,
        },
        ...withoutMainService,
      ];
    });
  };

  const handleAddSparePart = (productId: number) => {
    const prod = products.find((p) => p.id === productId);
    if (!prod) return;
    setQuoteItems((prev) => {
      const existingIdx = prev.findIndex((it) => !it.isService && it.productId === prod.id);
      if (existingIdx >= 0) {
        return prev.map((it, idx) =>
          idx === existingIdx
            ? {
                ...it,
                quantity: it.quantity + 1,
                subtotal: (it.quantity + 1) * it.unitPrice,
              }
            : it
        );
      }
      return [
        ...prev,
        {
          productId: prod.id,
          code: prod.code,
          name: prod.name,
          category: prod.category,
          quantity: 1,
          unitPrice: prod.price,
          subtotal: prod.price,
          isService: false,
        },
      ];
    });
  };

  const handleUpdateQty = (idx: number, delta: number) => {
    setQuoteItems((prev) =>
      prev
        .map((it, i) => {
          if (i !== idx) return it;
          const nextQty = Math.max(1, it.quantity + delta);
          return { ...it, quantity: nextQty, subtotal: nextQty * it.unitPrice };
        })
    );
  };

  const handleRemoveItem = (idx: number) => {
    setQuoteItems((prev) => prev.filter((_, i) => i !== idx));
  };

  const handleSubmit = (asDraft: boolean) => {
    if (!clientName.trim() || !rutValid) {
      alert("Por favor ingresa un RUT válido y el nombre del cliente.");
      return;
    }
    if (quoteItems.length === 0) {
      alert("Agrega al menos un servicio o repuesto al detalle económico.");
      return;
    }

    createQuote(
      {
        expiresAt: new Date(Date.now() + 15 * 86400000).toISOString(),
        sellerId: user?.id || "usr-vend-201",
        sellerName: selectedProfessional,
        clientName: clientName.trim(),
        clientRut: clientRut.trim(),
        clientEmail: clientEmail.trim() || "cliente@empresa.cl",
        clientPhone: clientPhone.trim() || "+56 9 8765 4321",
        clientCommune: selectedCommune,
        clientAddress: clientAddress.trim() || `Atención en ${selectedCommune}`,
        jobTitle: jobTitle.trim() || selectedTemplate,
        serviceTypeTemplate: selectedTemplate,
        isPriorSiteVisitRequired,
        requiresSecOfficialCertification,
        referenceQuoteId: referenceQuote.trim() || "-",
        items: quoteItems,
        notes,
      },
      asDraft
    );

    onSuccess();
  };

  const inputClass =
    "w-full h-10 px-3 rounded-lg border border-slate-300 bg-white text-xs text-slate-800 outline-none focus:border-slate-900 focus:ring-2 focus:ring-slate-200 transition";
  const labelClass = "block text-[11px] font-semibold text-slate-600 mb-1.5";

  return (
    <div className="max-w-6xl mx-auto space-y-6 pb-12">
      {/* Cabecera */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-xl font-bold text-slate-900">Nueva Solicitud de Cotización</h1>
          <p className="text-xs text-slate-500 mt-0.5">
            Complete los datos del cliente, el detalle técnico del trabajo y asigne un profesional disponible.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={onBack}
            className="px-3.5 py-2 rounded-lg border border-slate-300 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition cursor-pointer"
          >
            Volver al listado
          </button>
          <button
            type="button"
            onClick={() => handleSubmit(true)}
            className="px-3.5 py-2 rounded-lg bg-slate-100 hover:bg-slate-200 text-xs font-semibold text-slate-800 transition cursor-pointer"
          >
            Guardar Borrador
          </button>
          <button
            type="button"
            onClick={() => handleSubmit(false)}
            className="px-4 py-2 rounded-lg bg-slate-900 hover:bg-slate-800 text-xs font-semibold text-white transition cursor-pointer"
          >
            Emitir Solicitud
          </button>
        </div>
      </div>

      {/* BLOQUE 1: Datos del Cliente */}
      <section className="bg-white rounded-xl border border-slate-200 shadow-2xs overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-100 flex items-center gap-3 bg-slate-50/60">
          <span className="w-6 h-6 rounded-full bg-slate-900 text-white text-xs font-bold flex items-center justify-center">
            1
          </span>
          <div>
            <h2 className="text-sm font-bold text-slate-900">Datos del Cliente</h2>
            <p className="text-[11px] text-slate-500">Identificación tributaria, contacto y dirección de atención.</p>
          </div>
        </div>

        <div className="p-6 grid grid-cols-1 md:grid-cols-12 gap-4">
          <div className="md:col-span-3">
            <label className={labelClass}>RUT *</label>
            <input
              type="text"
              placeholder="Ej: 76.123.456-7"
              value={clientRut}
              onChange={(e) => setClientRut(e.target.value)}
              className={`${inputClass} ${
                clientRut && !rutValid ? "border-red-400 focus:border-red-500 focus:ring-red-100" : ""
              }`}
            />
            {clientRut && !rutValid && (
              <p className="text-[10px] text-red-600 mt-1">Formato esperado: 12.345.678-9</p>
            )}
          </div>

          <div className="md:col-span-5">
            <label className={labelClass}>Nombre o Razón Social *</label>
            <input
              type="text"
              placeholder="Nombre completo o empresa"
              value={clientName}
              onChange={(e) => setClientName(e.target.value)}
              className={inputClass}
            />
          </div>

          <div className="md:col-span-4">
            <label className={labelClass}>Correo electrónico</label>
            <input
              type="email"
              placeholder="contacto@cliente.cl"
              value={clientEmail}
              onChange={(e) => setClientEmail(e.target.value)}
              className={inputClass}
            />
          </div>

          <div className="md:col-span-3">
            <label className={labelClass}>Teléfono de contacto</label>
            <input
              type="tel"
              placeholder="+56 9 0000 0000"
              value={clientPhone}
              onChange={(e) => setClientPhone(e.target.value)}
              className={inputClass}
            />
          </div>

          <div className="md:col-span-5">
            <label className={labelClass}>Dirección de atención *</label>
            <input
              type="text"
              placeholder="Calle, número, oficina o referencia"
              value={clientAddress}
              onChange={(e) => setClientAddress(e.target.value)}
              className={inputClass}
            />
          </div>

          <div className="md:col-span-4">
            <label className={labelClass}>Comuna</label>
            <select
              value={selectedCommune}
              onChange={(e) => setSelectedCommune(e.target.value)}
              className={inputClass}
            >
              {communesCoverage.map((c) => (
                <option key={c.commune} value={c.commune}>
                  {c.commune} {c.highlightZone ? "· Zona activa" : ""}
                </option>
              ))}
            </select>
          </div>

          {hasCommuneRestriction && (
            <div className="md:col-span-12 p-3 bg-amber-50 border border-amber-200 rounded-lg text-amber-800 text-xs">
              <strong>Restricción zonal ({selectedCommune}):</strong> {communeInfo?.zoneRestrictionNotes}
            </div>
          )}
        </div>
      </section>

      {/* BLOQUE 2: Detalles del Trabajo + Detalle Económico (lado a lado) */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Izquierda: Detalles del Trabajo */}
        <section className="lg:col-span-8 bg-white rounded-xl border border-slate-200 shadow-2xs overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-100 flex items-center gap-3 bg-slate-50/60">
            <span className="w-6 h-6 rounded-full bg-slate-900 text-white text-xs font-bold flex items-center justify-center">
              2
            </span>
            <div>
              <h2 className="text-sm font-bold text-slate-900">Detalles del Trabajo</h2>
              <p className="text-[11px] text-slate-500">
                Seleccione el tipo de servicio para cargar su detalle y agregue repuestos si corresponde.
              </p>
            </div>
          </div>

          <div className="p-6 space-y-5">
            <div className="grid grid-cols-1 sm:grid-cols-12 gap-4">
              <div className="sm:col-span-8">
                <label className={labelClass}>Tipo de Servicio *</label>
                <select
                  value={selectedTemplate}
                  onChange={(e) => handleTemplateChange(e.target.value)}
                  className={inputClass}
                >
                  {SERVICE_TEMPLATES.map((t) => (
                    <option key={t.id} value={t.label}>
                      {t.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className="sm:col-span-4">
                <label className={labelClass}>Ref. Cotización</label>
                <input
                  type="text"
                  placeholder="#COT-0000008"
                  value={referenceQuote}
                  onChange={(e) => setReferenceQuote(e.target.value)}
                  className={inputClass}
                />
              </div>
            </div>

            <div>
              <label className={labelClass}>Detalle del servicio</label>
              <textarea
                rows={2}
                value={jobTitle}
                onChange={(e) => setJobTitle(e.target.value)}
                placeholder="Descripción técnica que se desprende del servicio..."
                className="w-full p-3 rounded-lg border border-slate-300 bg-white text-xs text-slate-800 outline-none focus:border-slate-900 focus:ring-2 focus:ring-slate-200 transition resize-none"
              />
            </div>

            <div className="flex flex-wrap items-center gap-6 py-2 border-y border-slate-100">
              <label className="flex items-center gap-2.5 cursor-pointer select-none">
                <input
                  type="checkbox"
                  checked={isPriorSiteVisitRequired}
                  onChange={(e) => setIsPriorSiteVisitRequired(e.target.checked)}
                  className="w-4 h-4 rounded border-slate-300 text-slate-900 focus:ring-slate-900"
                />
                <span className="text-xs font-medium text-slate-700">Requiere visita técnica previa</span>
              </label>

              <label className="flex items-center gap-2.5 cursor-pointer select-none">
                <input
                  type="checkbox"
                  checked={requiresSecOfficialCertification}
                  onChange={(e) => setRequiresSecOfficialCertification(e.target.checked)}
                  className="w-4 h-4 rounded border-slate-300 text-slate-900 focus:ring-slate-900"
                />
                <span className="text-xs font-medium text-slate-700">Incluye certificación SEC (TE1)</span>
              </label>
            </div>

            {/* Ítems y Repuestos */}
            <div className="space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="text-xs font-bold text-slate-800">Servicios y Repuestos Incluidos</span>
                <select
                  onChange={(e) => {
                    if (e.target.value) {
                      handleAddSparePart(Number(e.target.value));
                      e.target.value = "";
                    }
                  }}
                  defaultValue=""
                  className="text-xs h-9 px-3 rounded-lg border border-slate-300 bg-white text-slate-700"
                >
                  <option value="" disabled>
                    + Agregar repuesto del inventario...
                  </option>
                  {products.map((p) => (
                    <option key={p.id} value={p.id}>
                      [{p.code}] {p.name} - {formatPrice(p.price)} (Stock: {p.stock})
                    </option>
                  ))}
                </select>
              </div>

              <div className="overflow-x-auto border border-slate-200 rounded-lg">
                <table className="w-full text-xs text-left border-collapse">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-50 text-slate-600 font-semibold">
                      <th className="py-2 px-3">Ítem</th>
                      <th className="py-2 px-3 text-center">Tipo</th>
                      <th className="py-2 px-3 text-center">Cant.</th>
                      <th className="py-2 px-3 text-right">Subtotal</th>
                      <th className="py-2 px-3 text-center">Acción</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {quoteItems.map((it, idx) => (
                      <tr key={`${it.code}-${idx}`} className="hover:bg-slate-50/60">
                        <td className="py-2.5 px-3">
                          <div className="font-semibold text-slate-900">{it.name}</div>
                          <div className="text-[10px] font-mono text-slate-400">
                            {it.code} · {formatPrice(it.unitPrice)} c/u
                          </div>
                        </td>
                        <td className="py-2.5 px-3 text-center">
                          <span
                            className={`px-2 py-0.5 rounded text-[10px] font-semibold ${
                              it.isService ? "bg-blue-50 text-blue-700" : "bg-emerald-50 text-emerald-700"
                            }`}
                          >
                            {it.isService ? "Servicio" : "Repuesto"}
                          </span>
                        </td>
                        <td className="py-2.5 px-3 text-center">
                          <div className="inline-flex items-center gap-1.5">
                            <button
                              type="button"
                              onClick={() => handleUpdateQty(idx, -1)}
                              className="w-6 h-6 rounded border border-slate-200 hover:bg-slate-100 text-slate-700 font-bold cursor-pointer"
                            >
                              -
                            </button>
                            <span className="w-5 text-center font-semibold">{it.quantity}</span>
                            <button
                              type="button"
                              onClick={() => handleUpdateQty(idx, 1)}
                              className="w-6 h-6 rounded border border-slate-200 hover:bg-slate-100 text-slate-700 font-bold cursor-pointer"
                            >
                              +
                            </button>
                          </div>
                        </td>
                        <td className="py-2.5 px-3 text-right font-bold text-slate-900">
                          {formatPrice(it.subtotal)}
                        </td>
                        <td className="py-2.5 px-3 text-center">
                          <button
                            type="button"
                            onClick={() => handleRemoveItem(idx)}
                            className="text-[11px] font-semibold text-red-600 hover:underline cursor-pointer"
                          >
                            Quitar
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>

            <div>
              <label className={labelClass}>Observaciones adicionales</label>
              <input
                type="text"
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                placeholder="Indicaciones de acceso o requerimientos del cliente..."
                className={inputClass}
              />
            </div>
          </div>
        </section>

        {/* Derecha: Detalle Económico (Sticky) */}
        <aside className="lg:col-span-4 lg:sticky lg:top-20 bg-white rounded-xl border border-slate-200 shadow-2xs overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-100 bg-slate-50/60">
            <h2 className="text-sm font-bold text-slate-900">Detalle Económico</h2>
            <p className="text-[11px] text-slate-500">Resumen actualizado en tiempo real.</p>
          </div>

          <div className="p-5 space-y-4">
            <div className="space-y-2 max-h-52 overflow-y-auto pr-1">
              {quoteItems.map((it, idx) => (
                <div key={`summary-${idx}`} className="flex items-start justify-between gap-2 text-xs">
                  <div className="text-slate-600 leading-snug">
                    <span className="font-semibold text-slate-800">{it.quantity}×</span> {it.name}
                  </div>
                  <span className="font-semibold text-slate-900 shrink-0">{formatPrice(it.subtotal)}</span>
                </div>
              ))}
            </div>

            <div className="pt-3 border-t border-slate-200 space-y-2 text-xs">
              <div className="flex justify-between text-slate-600">
                <span>Subtotal Neto</span>
                <span className="font-semibold text-slate-900">{formatPrice(quoteSubtotal)}</span>
              </div>
              <div className="flex justify-between text-slate-600">
                <span>IVA (19%)</span>
                <span className="font-semibold text-slate-900">{formatPrice(quoteIva)}</span>
              </div>
              <div className="flex justify-between items-baseline pt-2 border-t border-slate-200">
                <span className="text-sm font-bold text-slate-900">Total Cotización</span>
                <span className="text-lg font-extrabold text-slate-900">{formatPrice(quoteTotal)}</span>
              </div>
            </div>
          </div>
        </aside>
      </div>

      {/* BLOQUE 3: Profesionales Disponibles */}
      <section className="bg-white rounded-xl border border-slate-200 shadow-2xs overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-100 flex items-center gap-3 bg-slate-50/60">
          <span className="w-6 h-6 rounded-full bg-slate-900 text-white text-xs font-bold flex items-center justify-center">
            3
          </span>
          <div>
            <h2 className="text-sm font-bold text-slate-900">Profesionales Disponibles</h2>
            <p className="text-[11px] text-slate-500">Asigne al profesional o ejecutivo responsable de la solicitud.</p>
          </div>
        </div>

        <div className="p-6 max-w-md">
          <label className={labelClass}>Profesional asignado *</label>
          <select
            value={selectedProfessional}
            onChange={(e) => setSelectedProfessional(e.target.value)}
            className={inputClass}
          >
            {availableProfessionals.map((prof) => (
              <option key={prof} value={prof}>
                {prof}
              </option>
            ))}
          </select>
        </div>
      </section>
    </div>
  );
};
