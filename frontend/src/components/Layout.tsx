import { useEffect } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import { Footer } from './Footer'
import { Navbar } from './Navbar'

export function Layout() {
  const { pathname, hash, key } = useLocation()
  const esAuth = pathname === '/login' || pathname === '/registro'

  useEffect(() => {
    if (!hash) {
      return
    }

    const id = decodeURIComponent(hash.slice(1))
    const frame = requestAnimationFrame(() => {
      document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
    })

    return () => cancelAnimationFrame(frame)
  }, [hash, key, pathname])

  return (
    <div className={esAuth ? 'auth-page login-bg' : undefined}>
      <Navbar />
      <Outlet />
      <Footer />
    </div>
  )
}
