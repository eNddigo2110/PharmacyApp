import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'

interface PendingUser {
  userId: number
  email: string
  firstname: string
  lastname: string
  role: string
  status: string
  createdAt: string
}

export default function AdminApprovalPanel() {
  const navigate = useNavigate()
  const [pendingUsers, setPendingUsers] = useState<PendingUser[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [approving, setApproving] = useState<number | null>(null)

  useEffect(() => {
    fetchPendingUsers()
  }, [])

  const fetchPendingUsers = async () => {
    try {
      setLoading(true)
      const response = await api.get('/admin/users/pending')
      setPendingUsers(response.data.data || [])
    } catch (err: any) {
      console.error('Failed to fetch pending users:', err)
      setError('Failed to load pending users')
    } finally {
      setLoading(false)
    }
  }

  const handleApprove = async (userId: number) => {
    try {
      setApproving(userId)
      await api.post(`/admin/users/${userId}/approve`)
      setPendingUsers(pendingUsers.filter(u => u.userId !== userId))
      alert('User approved successfully!')
    } catch (err: any) {
      console.error('Failed to approve user:', err)
      alert('Failed to approve user')
    } finally {
      setApproving(null)
    }
  }

  const handleReject = async (userId: number) => {
    if (!window.confirm('Are you sure you want to reject this user?')) {
      return
    }

    try {
      setApproving(userId)
      await api.post(`/admin/users/${userId}/reject`)
      setPendingUsers(pendingUsers.filter(u => u.userId !== userId))
      alert('User rejected')
    } catch (err: any) {
      console.error('Failed to reject user:', err)
      alert('Failed to reject user')
    } finally {
      setApproving(null)
    }
  }

  if (loading) {
    return <div className="text-center py-8">Loading pending users...</div>
  }

  return (
    <div className="p-6">
      <div className="mb-6">
        <h1 className="text-3xl font-bold text-gray-900 mb-2">User Approvals</h1>
        <p className="text-gray-600">Manage pending user registrations</p>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 rounded p-4 text-red-800 mb-6">
          {error}
        </div>
      )}

      {pendingUsers.length === 0 ? (
        <div className="bg-blue-50 border border-blue-200 rounded p-6 text-center">
          <p className="text-blue-800">No pending user registrations</p>
        </div>
      ) : (
        <div className="bg-white rounded-lg shadow overflow-hidden">
          <table className="w-full">
            <thead className="bg-gray-50 border-b">
              <tr>
                <th className="px-6 py-3 text-left text-sm font-semibold text-gray-700">Name</th>
                <th className="px-6 py-3 text-left text-sm font-semibold text-gray-700">Email</th>
                <th className="px-6 py-3 text-left text-sm font-semibold text-gray-700">Registered</th>
                <th className="px-6 py-3 text-left text-sm font-semibold text-gray-700">Actions</th>
              </tr>
            </thead>
            <tbody>
              {pendingUsers.map((user) => (
                <tr key={user.userId} className="border-b hover:bg-gray-50">
                  <td className="px-6 py-4 text-sm">
                    <div className="font-medium text-gray-900">
                      {user.firstname} {user.lastname}
                    </div>
                  </td>
                  <td className="px-6 py-4 text-sm text-gray-600">{user.email}</td>
                  <td className="px-6 py-4 text-sm text-gray-500">
                    {new Date(user.createdAt).toLocaleDateString('en-US', {
                      year: 'numeric',
                      month: 'short',
                      day: 'numeric',
                    })}
                  </td>
                  <td className="px-6 py-4 text-sm">
                    <div className="flex gap-2">
                      <button
                        onClick={() => handleApprove(user.userId)}
                        disabled={approving === user.userId}
                        className="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 disabled:opacity-50"
                      >
                        {approving === user.userId ? 'Approving...' : 'Approve'}
                      </button>
                      <button
                        onClick={() => handleReject(user.userId)}
                        disabled={approving === user.userId}
                        className="px-4 py-2 bg-red-600 text-white rounded hover:bg-red-700 disabled:opacity-50"
                      >
                        {approving === user.userId ? 'Processing...' : 'Reject'}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
