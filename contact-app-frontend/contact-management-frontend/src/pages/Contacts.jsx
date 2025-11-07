import React, { useState, useEffect } from 'react';
import { contactAPI } from '../services/api';
import { toast } from 'react-toastify';
import { FaPlus, FaSearch, FaFileExport, FaFileImport } from 'react-icons/fa';
import ContactCard from '../components/ContactCard';
import ContactModal from '../components/ContactModal';
import DeleteConfirmModal from '../components/DeleteConfirmModal';
import ImportExportModal from '../components/ImportExportModal';
import Pagination from '../components/Pagination';
import Navbar from '../components/Navbar';

const Contacts = () => {
    const [contacts, setContacts] = useState([]);
    const [loading, setLoading] = useState(false);
    const [searchQuery, setSearchQuery] = useState('');
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalItems, setTotalItems] = useState(0);

    // Modal states
    const [showContactModal, setShowContactModal] = useState(false);
    const [showDeleteModal, setShowDeleteModal] = useState(false);
    const [showImportExportModal, setShowImportExportModal] = useState(false);
    const [selectedContact, setSelectedContact] = useState(null);
    const [contactToDelete, setContactToDelete] = useState(null);
    const [modalMode, setModalMode] = useState('create'); // 'create' or 'edit'

    useEffect(() => {
        fetchContacts();
    }, [currentPage]);

    const fetchContacts = async () => {
        setLoading(true);
        try {
            const response = await contactAPI.getAll(currentPage, 10);
            const { contacts: data, totalPages: pages, totalItems: items } = response.data.data;
            setContacts(data);
            setTotalPages(pages);
            setTotalItems(items);
        } catch (error) {
            toast.error('Failed to fetch contacts');
        } finally {
            setLoading(false);
        }
    };

    const handleSearch = async () => {
        if (!searchQuery.trim()) {
            fetchContacts();
            return;
        }

        setLoading(true);
        try {
            const response = await contactAPI.search(searchQuery, currentPage, 10);
            const { contacts: data, totalPages: pages, totalItems: items } = response.data.data;
            setContacts(data);
            setTotalPages(pages);
            setTotalItems(items);
        } catch (error) {
            toast.error('Search failed');
        } finally {
            setLoading(false);
        }
    };

    const handleCreateContact = () => {
        setModalMode('create');
        setSelectedContact(null);
        setShowContactModal(true);
    };

    const handleEditContact = (contact) => {
        setModalMode('edit');
        setSelectedContact(contact);
        setShowContactModal(true);
    };

    const handleDeleteClick = (contact) => {
        setContactToDelete(contact);
        setShowDeleteModal(true);
    };

    const handleDeleteConfirm = async () => {
        try {
            await contactAPI.delete(contactToDelete.id);
            toast.success('Contact deleted successfully');
            setShowDeleteModal(false);
            setContactToDelete(null);
            fetchContacts();
        } catch (error) {
            toast.error('Failed to delete contact');
        }
    };

    const handleContactSaved = () => {
        setShowContactModal(false);
        setSelectedContact(null);
        fetchContacts();
    };

    const handlePageChange = (page) => {
        setCurrentPage(page);
    };

    const handleSearchKeyPress = (e) => {
        if (e.key === 'Enter') {
            handleSearch();
        }
    };

    return (
        <div className="min-h-screen bg-gray-50">
            <Navbar />

            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                <div className="mb-8">
                    <h1 className="text-3xl font-bold text-gray-900">My Contacts</h1>
                    <p className="mt-2 text-sm text-gray-600">
                        Manage Contacts efficiently
                    </p>
                </div>

                <div className="bg-white rounded-lg shadow-md p-4 mb-6">
                    <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
                        {/* Search */}
                        <div className="flex-1 max-w-md">
                            <div className="relative">
                                <input
                                    type="text"
                                    value={searchQuery}
                                    onChange={(e) => setSearchQuery(e.target.value)}
                                    onKeyPress={handleSearchKeyPress}
                                    placeholder="Search by name..."
                                    className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                                />
                                <FaSearch className="absolute left-3 top-3 text-gray-400" />
                                <button
                                    onClick={handleSearch}
                                    className="absolute right-2 top-1.5 px-3 py-1 bg-primary-600 text-white text-sm rounded-md hover:bg-primary-700"
                                >
                                    Search
                                </button>
                            </div>
                        </div>

                        <div className="flex gap-2">
                            <button
                                onClick={() => setShowImportExportModal(true)}
                                className="flex items-center gap-2 px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors"
                            >
                                <FaFileImport />
                                <span className="hidden sm:inline">Import/Export</span>
                            </button>
                            <button
                                onClick={handleCreateContact}
                                className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
                            >
                                <FaPlus />
                                <span>New Contact</span>
                            </button>
                        </div>
                    </div>
                </div>

                <div className="mb-4 text-sm text-gray-600">
                    Total Contacts: <span className="font-semibold">{totalItems}</span>
                </div>

                {loading ? (
                    <div className="flex justify-center items-center py-20">
                        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
                    </div>
                ) : contacts.length === 0 ? (
                    <div className="bg-white rounded-lg shadow-md p-12 text-center">
                        <p className="text-gray-500 text-lg">No contacts found</p>
                        <button
                            onClick={handleCreateContact}
                            className="mt-4 px-6 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                        >
                            Create Your First Contact
                        </button>
                    </div>
                ) : (
                    <>
                        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                            {contacts.map((contact) => (
                                <ContactCard
                                    key={contact.id}
                                    contact={contact}
                                    onEdit={handleEditContact}
                                    onDelete={handleDeleteClick}
                                />
                            ))}
                        </div>

                        {totalPages > 1 && (
                            <Pagination
                                currentPage={currentPage}
                                totalPages={totalPages}
                                onPageChange={handlePageChange}
                            />
                        )}
                    </>
                )}
            </div>

            {/* Modals */}
            {showContactModal && (
                <ContactModal
                    mode={modalMode}
                    contact={selectedContact}
                    onClose={() => setShowContactModal(false)}
                    onSave={handleContactSaved}
                />
            )}

            {showDeleteModal && (
                <DeleteConfirmModal
                    contactName={`${contactToDelete?.firstName} ${contactToDelete?.lastName}`}
                    onConfirm={handleDeleteConfirm}
                    onCancel={() => setShowDeleteModal(false)}
                />
            )}

            {showImportExportModal && (
                <ImportExportModal
                    onClose={() => setShowImportExportModal(false)}
                    onImportSuccess={fetchContacts}
                />
            )}
        </div>
    );
};

export default Contacts;