import React, { useState, useEffect } from "react";
import { useAuth } from "../../contexts/AuthContext";
import { SystemRole } from "../../types/commercial";

export type ExecutiveSection =
  | "ventas-hub"
  | "ventas-cotizaciones"
  | "ventas-nueva"
  | "mkt-hub"
  | "mkt-nueva"
  | "mkt-campanas"
  | "mkt-catalogo"
  | "mkt-resenas"
  | "jefatura-hub"
  | "jefatura-aprobaciones"
  | "jefatura-reportes"
  | "jefatura-comunas"
  | "mi-perfil";

interface ExecutiveShellProps {
  activeSection: ExecutiveSection;
  onSelectSection: (section: ExecutiveSection) => void;
  children: React.ReactNode;
}

const ROL_ETIQUETA: Record<SystemRole, string> = {
  CLIENTE: "Cliente",
  VENDEDOR: "Ejecutivo de Ventas",
  ASISTENTE_MARKETING: "Asistente de Marketing",
  JEFE_VENTAS: "Jefe de Ventas y Operaciones",
};

type NavGroup = "Ventas" | "Marketing" | "Jefatura" | "Mi espacio";

interface NavOption {
  id: ExecutiveSection;
  label: string;
  group: NavGroup;
  roles: SystemRole[];
}

const GROUP_ORDER: NavGroup[] = ["Ventas", "Marketing", "Jefatura", "Mi espacio"];

const MENU_ITEMS: NavOption[] = [
  // Ventas
  { id: "ventas-hub", label: "Resumen de Ventas", group: "Ventas", roles: ["VENDEDOR", "JEFE_VENTAS"] },
  { id: "ventas-cotizaciones", label: "Solicitudes de Cotización", group: "Ventas", roles: ["VENDEDOR", "JEFE_VENTAS"] },
  { id: "ventas-nueva", label: "Nueva Solicitud", group: "Ventas", roles: ["VENDEDOR", "JEFE_VENTAS"] },

  // Marketing
  { id: "mkt-hub", label: "Resumen de Marketing", group: "Marketing", roles: ["ASISTENTE_MARKETING", "JEFE_VENTAS"] },
  { id: "mkt-nueva", label: "Nueva Campaña", group: "Marketing", roles: ["ASISTENTE_MARKETING", "JEFE_VENTAS"] },
  { id: "mkt-campanas", label: "Registro de Campañas", group: "Marketing", roles: ["ASISTENTE_MARKETING", "JEFE_VENTAS"] },
  { id: "mkt-catalogo", label: "Fichas e Imágenes", group: "Marketing", roles: ["ASISTENTE_MARKETING", "VENDEDOR", "JEFE_VENTAS"] },
  { id: "mkt-resenas", label: "Reseñas de Clientes", group: "Marketing", roles: ["ASISTENTE_MARKETING", "VENDEDOR", "JEFE_VENTAS"] },

  // Jefatura
  { id: "jefatura-hub", label: "Resumen de Jefatura", group: "Jefatura", roles: ["JEFE_VENTAS"] },
  { id: "jefatura-aprobaciones", label: "Aprobación de Campañas", group: "Jefatura", roles: ["JEFE_VENTAS"] },
  { id: "jefatura-reportes", label: "KPIs y Reportes", group: "Jefatura", roles: ["JEFE_VENTAS", "VENDEDOR"] },
  { id: "jefatura-comunas", label: "Demanda por Comuna", group: "Jefatura", roles: ["JEFE_VENTAS"] },

  // Mi espacio
  { id: "mi-perfil", label: "Mi Cuenta y Seguridad", group: "Mi espacio", roles: ["VENDEDOR", "ASISTENTE_MARKETING", "JEFE_VENTAS"] },
];

const getInitials = (name: string) => {
  const parts = name.trim().split(/\s+/).filter(Boolean);
  if (parts.length === 0) return "DF";
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
  return `${parts[0][0]}${parts[parts.length - 1][0]}`.toUpperCase();
};

export const ExecutiveShell: React.FC<ExecutiveShellProps> = ({
  activeSection,
  onSelectSection,
  children,
}) => {
  const { user, logout } = useAuth();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  // Controla qué submenús están desplegados en el sidebar
  const [openGroups, setOpenGroups] = useState<Record<NavGroup, boolean>>({
    Ventas: true,
    Marketing: true,
    Jefatura: true,
    "Mi espacio": true,
  });

  // Asegura que el grupo de la sección activa siempre esté abierto
  useEffect(() => {
    const activeItem = MENU_ITEMS.find((i) => i.id === activeSection);
    if (activeItem) {
      setOpenGroups((prev) => ({ ...prev, [activeItem.group]: true }));
    }
  }, [activeSection]);

  if (!user) return null;

  const nombreSaludo =
    user.firstName?.trim() ||
    user.fullName?.trim().split(/\s+/)[0] ||
    user.email.split("@")[0];

  const nombreCompleto =
    [user.firstName, user.lastName].filter(Boolean).join(" ").trim() ||
    user.fullName ||
    nombreSaludo;

  const activeItem = MENU_ITEMS.find((i) => i.id === activeSection);
  const visibleItems = MENU_ITEMS.filter((item) => item.roles.includes(user.role));
  const groups = GROUP_ORDER.map((group) => ({
    group,
    items: visibleItems.filter((item) => item.group === group),
  })).filter((g) => g.items.length > 0);

  const toggleGroup = (group: NavGroup) => {
    setOpenGroups((prev) => ({ ...prev, [group]: !prev[group] }));
  };

  const handleNav = (id: ExecutiveSection) => {
    onSelectSection(id);
    setMobileMenuOpen(false);
  };

  return (
    <div className="min-h-dvh flex flex-col lg:flex-row bg-slate-50 text-slate-900">
      {/* Barra superior móvil */}
      <div className="lg:hidden sticky top-0 z-40 bg-white text-slate-900 px-4 h-14 flex items-center justify-between border-b border-slate-200">
        <div className="flex items-center gap-2.5 min-w-0">
          <img src="/digitalfix-128.png" alt="" className="w-7 h-7 object-contain shrink-0" />
          <span className="text-sm font-bold tracking-tight text-slate-900">
            Digital<span className="text-brand-600">Fix</span>
          </span>
          <span className="badge bg-brand-50 text-brand-700 border border-brand-200 truncate">
            {ROL_ETIQUETA[user.role]}
          </span>
        </div>
        <button
          type="button"
          onClick={() => setMobileMenuOpen((v) => !v)}
          aria-expanded={mobileMenuOpen}
          aria-controls="menu-ejecutivo"
          className="px-3 h-8 rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-semibold cursor-pointer transition-colors"
        >
          {mobileMenuOpen ? "Cerrar" : "Menú"}
        </button>
      </div>

      {/* Overlay móvil */}
      {mobileMenuOpen && (
        <div
          onClick={() => setMobileMenuOpen(false)}
          className="fixed inset-0 z-30 bg-slate-950/40 lg:hidden"
          aria-hidden="true"
        />
      )}

      {/* Sidebar Corporativo Blanco (emparejado con digitalfix-frontend) */}
      <aside
        id="menu-ejecutivo"
        className={`fixed lg:sticky top-0 left-0 z-40 h-dvh w-64 shrink-0 bg-white border-r border-slate-200 text-slate-900 flex flex-col justify-between transition-transform duration-200 ${
          mobileMenuOpen ? "translate-x-0" : "-translate-x-full lg:translate-x-0"
        }`}
      >
        <div className="flex flex-col min-h-0 flex-1">
          {/* Cabecera de marca */}
          <div className="px-5 pt-5 pb-4 flex items-center gap-3">
            <img src="/digitalfix-128.png" alt="" className="w-8 h-8 object-contain shrink-0" />
            <div className="min-w-0 leading-tight">
              <p className="text-[17px] font-bold tracking-tight text-slate-900">
                Digital<span className="text-brand-600">Fix</span>
              </p>
              <p className="text-[11px] font-medium text-slate-400 truncate">Gestión comercial</p>
            </div>
          </div>

          {/* Navegación por secciones limpias */}
          <nav aria-label="Menú ejecutivo" className="flex-1 overflow-y-auto px-3 py-2 space-y-4">
            {groups.map(({ group, items }) => {
              const isOpen = openGroups[group];

              return (
                <div key={group}>
                  <button
                    type="button"
                    onClick={() => toggleGroup(group)}
                    aria-expanded={isOpen}
                    className="w-full px-3 py-1.5 flex items-center justify-between text-left text-[11px] font-semibold uppercase tracking-wider text-slate-400 hover:text-slate-600 transition-colors cursor-pointer"
                  >
                    <span>{group}</span>
                    <span className="text-xs font-mono leading-none opacity-70">
                      {isOpen ? "−" : "+"}
                    </span>
                  </button>

                  {isOpen && (
                    <div className="mt-1 space-y-0.5">
                      {items.map((item) => {
                        const active = activeSection === item.id;
                        return (
                          <button
                            key={item.id}
                            type="button"
                            onClick={() => handleNav(item.id)}
                            aria-current={active ? "page" : undefined}
                            className={`relative w-full text-left px-3 min-h-[38px] rounded-lg text-[13.5px] transition-colors cursor-pointer flex items-center ${
                              active
                                ? "bg-brand-50 text-brand-700 font-semibold"
                                : "text-slate-600 hover:bg-slate-100 hover:text-slate-900 font-medium"
                            }`}
                          >
                            {active && (
                              <span
                                className="absolute -left-3 top-2 bottom-2 w-[3px] rounded-r bg-brand-600"
                                aria-hidden="true"
                              />
                            )}
                            <span className="truncate">{item.label}</span>
                          </button>
                        );
                      })}
                    </div>
                  )}
                </div>
              );
            })}
          </nav>
        </div>

        {/* Pie del sidebar */}
        <div className="px-5 py-3.5 border-t border-slate-200 flex items-center justify-between text-[11px] text-slate-400">
          <span>Portal Comercial</span>
          <span className="tabular-nums">v0.2.0</span>
        </div>
      </aside>

      {/* Área de trabajo */}
      <div className="flex-1 min-w-0 flex flex-col">
        {/* Topbar de escritorio (emparejado con digitalfix-frontend) */}
        <header className="hidden lg:flex sticky top-0 z-30 bg-white/90 backdrop-blur border-b border-slate-200 h-16 px-8 items-center justify-between gap-4">
          <div className="flex items-center gap-2 text-sm min-w-0">
            <span className="text-slate-500">DigitalFix</span>
            <span className="text-slate-400" aria-hidden="true">&gt;</span>
            <span className="font-semibold text-slate-900 truncate">
              {activeItem?.label ?? "Portal Comercial"}
            </span>
          </div>

          <div className="flex items-center gap-3 min-w-0">
            <div className="flex items-center gap-2.5 pl-3 border-l border-slate-200 min-w-0">
              <div
                className="w-9 h-9 rounded-full bg-brand-600 text-white flex items-center justify-center text-xs font-semibold shrink-0"
                aria-hidden="true"
              >
                {getInitials(nombreCompleto)}
              </div>
              <div className="min-w-0 leading-tight">
                <p className="text-[13px] font-semibold text-slate-900 truncate max-w-[180px]">
                  {nombreCompleto}
                </p>
                <p className="text-xs text-slate-500 truncate">{ROL_ETIQUETA[user.role]}</p>
              </div>
            </div>

            <button
              type="button"
              onClick={logout}
              className="h-9 px-3.5 rounded-lg border border-slate-200 bg-white hover:bg-slate-50 text-slate-700 text-xs font-semibold transition-colors cursor-pointer shrink-0"
            >
              Salir
            </button>
          </div>
        </header>

        {/* Contenido dinámico */}
        <main className="flex-1">{children}</main>
      </div>
    </div>
  );
};