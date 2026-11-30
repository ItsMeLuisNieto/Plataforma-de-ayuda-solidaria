import { useCallback, useEffect, useState } from 'react'
import { Modal } from '../components/Modal'
import { apiFetch, fetchJson, mensajeError } from '../lib/api'
import { formatearFecha } from '../lib/format'
import type { DonacionMonetaria } from '../types'

function claseEstado(estado: string): string {
  if (estado === 'REGISTRADO') {
    return 'bg-warning text-dark'
  }
  if (estado === 'VERIFICADO') {
    return 'bg-success'
  }
  if (estado === 'RECHAZADO') {
    return 'bg-danger'
  }
  return 'bg-secondary'
}

function formatearMonto(monto: number | string): string {
  return Number(monto).toLocaleString('es-PE', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

export default function DonacionesMonetarias() {
  const [donaciones, setDonaciones] = useState<DonacionMonetaria[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [filtro, setFiltro] = useState('TODOS')
  const [rechazoId, setRechazoId] = useState<number | null>(null)
  const [motivo, setMotivo] = useState('')
  const [procesando, setProcesando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      setCargando(true)
      setDonaciones(await fetchJson<DonacionMonetaria[]>('/api/donaciones-monetarias'))
      setError('')
    } catch (errorCarga: unknown) {
      setError(errorCarga instanceof Error ? errorCarga.message : 'No se pudieron cargar los pagos.')
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => {
    queueMicrotask(() => {
      void cargar()
    })
  }, [cargar])

  const verificar = async (id: number) => {
    setProcesando(true)
    try {
      const respuesta = await apiFetch(`/api/donaciones-monetarias/${id}/verificar`, { method: 'POST' })
      if (!respuesta.ok) {
        throw new Error(await mensajeError(respuesta))
      }
      await cargar()
    } catch (errorVerificar: unknown) {
      setError(errorVerificar instanceof Error ? errorVerificar.message : 'No se pudo verificar el pago.')
    } finally {
      setProcesando(false)
    }
  }

  const confirmarRechazo = async () => {
    if (rechazoId === null) {
      return
    }
    setProcesando(true)
    try {
      const respuesta = await apiFetch(`/api/donaciones-monetarias/${rechazoId}/rechazar`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ motivo }),
      })
      if (!respuesta.ok) {
        throw new Error(await mensajeError(respuesta))
      }
      setRechazoId(null)
      await cargar()
    } catch (errorRechazo: unknown) {
      setError(errorRechazo instanceof Error ? errorRechazo.message : 'No se pudo rechazar el pago.')
    } finally {
      setProcesando(false)
    }
  }

  const visibles =
    filtro === 'TODOS' ? donaciones : donaciones.filter((donacion) => donacion.estado === filtro)

  return (
    <main className="container my-5">
      <div className="row mb-4 align-items-center">
        <div className="col">
          <h2 className="text-dark fw-bold mb-1">
            <i className="fas fa-money-bill-wave text-success me-2" /> Donaciones Monetarias
          </h2>
          <p className="text-muted mb-0">
            Yapeos y Plines registrados por los donantes. Al verificar, el monto suma al progreso de su campaña.
          </p>
        </div>
        <div className="col-auto">
          <select
            className="form-select form-select-sm"
            value={filtro}
            onChange={(evento) => setFiltro(evento.target.value)}
            aria-label="Filtrar por estado"
          >
            <option value="TODOS">Todos</option>
            <option value="REGISTRADO">Registrado</option>
            <option value="VERIFICADO">Verificado</option>
            <option value="RECHAZADO">Rechazado</option>
          </select>
        </div>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="card border-0 shadow-sm rounded-4 overflow-hidden">
        <div className="card-body p-4 bg-white">
          <div className="table-responsive">
            <table className="table table-hover align-middle mb-0">
              <thead className="table-dark text-uppercase fs-7">
                <tr>
                  <th>ID</th>
                  <th>Donante</th>
                  <th>Método</th>
                  <th>Monto</th>
                  <th>Código operación</th>
                  <th>Campaña</th>
                  <th>Fecha pago</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {cargando && (
                  <tr>
                    <td colSpan={9} className="text-center text-muted py-4">
                      Cargando pagos...
                    </td>
                  </tr>
                )}

                {!cargando && visibles.length === 0 && (
                  <tr>
                    <td colSpan={9} className="text-center text-muted py-4">
                      No hay pagos con ese estado.
                    </td>
                  </tr>
                )}

                {!cargando &&
                  visibles.map((donacion) => (
                    <tr key={donacion.id}>
                      <td className="fw-bold">#{donacion.id}</td>
                      <td>{donacion.nombreDonante}</td>
                      <td>
                        <span
                          className={`badge ${
                            donacion.metodoPago === 'YAPE'
                              ? 'bg-primary-subtle text-primary-emphasis'
                              : 'bg-warning-subtle text-warning-emphasis'
                          }`}
                        >
                          {donacion.metodoPago}
                        </span>
                      </td>
                      <td className="fw-bold text-dark">S/ {formatearMonto(donacion.monto)}</td>
                      <td className="font-monospace">{donacion.codigoOperacion}</td>
                      <td>{donacion.campanaTitulo ?? '-'}</td>
                      <td>{formatearFecha(donacion.fechaDonacion)}</td>
                      <td>
                        <span className={`badge ${claseEstado(donacion.estado)}`}>{donacion.estado}</span>
                      </td>
                      <td>
                        {donacion.estado === 'REGISTRADO' ? (
                          <div className="d-flex gap-2">
                            <button
                              type="button"
                              className="btn btn-success btn-sm"
                              disabled={procesando}
                              onClick={() => void verificar(donacion.id)}
                            >
                              Verificar
                            </button>
                            <button
                              type="button"
                              className="btn btn-outline-danger btn-sm"
                              onClick={() => {
                                setRechazoId(donacion.id)
                                setMotivo('')
                              }}
                            >
                              Rechazar
                            </button>
                          </div>
                        ) : (
                          <span className="small text-muted">
                            {donacion.verificadoPor ?? '-'}
                          </span>
                        )}
                      </td>
                    </tr>
                  ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <Modal
        show={rechazoId !== null}
        titulo="Rechazar pago"
        onClose={() => setRechazoId(null)}
      >
        <div className="mb-3">
          <label htmlFor="motivoRechazoPago" className="form-label fw-semibold">
            Motivo del rechazo (opcional)
          </label>
          <textarea
            id="motivoRechazoPago"
            className="form-control"
            rows={3}
            placeholder="Ej: El código de operación no coincide"
            value={motivo}
            onChange={(evento) => setMotivo(evento.target.value)}
          />
        </div>
        <button
          type="button"
          className="btn btn-danger w-100"
          disabled={procesando}
          onClick={() => void confirmarRechazo()}
        >
          Rechazar
        </button>
      </Modal>
    </main>
  )
}
