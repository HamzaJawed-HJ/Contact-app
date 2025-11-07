import React, { useState } from 'react';
import { contactAPI } from '../services/api';
import { toast } from 'react-toastify';
import { FaTimes, FaFileDownload, FaFileUpload, FaFileCsv, FaFileExcel } from 'react-icons/fa';

const ImportExportModal = ({ onClose, onImportSuccess }) => {
  const [loading, setLoading] = useState(false);
  const [selectedFile, setSelectedFile] = useState(null);
  const [importType, setImportType] = useState('csv'); // 'csv' or 'excel'

  const handleExportCSV = async () => {
    setLoading(true);
    try {
      const response = await contactAPI.exportCSV();
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'contacts.csv');
      document.body.appendChild(link);
      link.click();
      link.remove();
      toast.success('Contacts exported to CSV successfully!');
    } catch (error) {
      toast.error('Failed to export contacts');
    } finally {
      setLoading(false);
    }
  };

  const handleExportExcel = async () => {
    setLoading(true);
    try {
      const response = await contactAPI.exportExcel();
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'contacts.xlsx');
      document.body.appendChild(link);
      link.click();
      link.remove();
      toast.success('Contacts exported to Excel successfully!');
    } catch (error) {
      toast.error('Failed to export contacts');
    } finally {
      setLoading(false);
    }
  };

  const handleFileSelect = (e) => {
    const file = e.target.files[0];
    if (file) {
      setSelectedFile(file);
    }
  };

  const handleImport = async () => {
    if (!selectedFile) {
      toast.error('Please select a file to import');
      return;
    }

    setLoading(true);
    try {
      let response;
      if (importType === 'csv') {
        response = await contactAPI.importCSV(selectedFile);
      } else {
        response = await contactAPI.importExcel(selectedFile);
      }

      const importedCount = response.data.data.importedCount;
      toast.success(`Successfully imported ${importedCount} contacts!`);
      onImportSuccess();
      onClose();
    } catch (error) {
      const errorMessage = error.response?.data?.message || 'Import failed';
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-lg shadow-2xl max-w-2xl w-full">

        <div className="border-b border-gray-200 px-6 py-4 flex justify-between items-center">
          <h2 className="text-2xl font-bold text-gray-900">Import/Export Contacts</h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 transition-colors"
          >
            <FaTimes size={24} />
          </button>
        </div>

        <div className="p-6 space-y-6">
          {/* Export Section */}
          <div>
            <h3 className="text-lg font-semibold text-gray-900 mb-3 flex items-center gap-2">
              <FaFileDownload className="text-primary-600" />
              Export Contacts
            </h3>
            <div className="flex gap-3">
              <button
                onClick={handleExportCSV}
                disabled={loading}
                className="flex-1 flex items-center justify-center gap-2 px-4 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-50 transition-colors"
              >
                <FaFileCsv />
                Export as CSV
              </button>
              <button
                onClick={handleExportExcel}
                disabled={loading}
                className="flex-1 flex items-center justify-center gap-2 px-4 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 transition-colors"
              >
                <FaFileExcel />
                Export as Excel
              </button>
            </div>
          </div>

          <div className="border-t border-gray-200"></div>

          {/* Import Section */}
          <div>
            <h3 className="text-lg font-semibold text-gray-900 mb-3 flex items-center gap-2">
              <FaFileUpload className="text-primary-600" />
              Import Contacts
            </h3>

            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Select File Type
              </label>
              <div className="flex gap-4">
                <label className="flex items-center gap-2 cursor-pointer">
                  <input
                    type="radio"
                    value="csv"
                    checked={importType === 'csv'}
                    onChange={(e) => setImportType(e.target.value)}
                    className="w-4 h-4 text-primary-600"
                  />
                  <span className="text-sm text-gray-700">CSV File</span>
                </label>
                <label className="flex items-center gap-2 cursor-pointer">
                  <input
                    type="radio"
                    value="excel"
                    checked={importType === 'excel'}
                    onChange={(e) => setImportType(e.target.value)}
                    className="w-4 h-4 text-primary-600"
                  />
                  <span className="text-sm text-gray-700">Excel File</span>
                </label>
              </div>
            </div>

            {/* File Upload */}
            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Choose File
              </label>
              <input
                type="file"
                accept={importType === 'csv' ? '.csv' : '.xlsx,.xls'}
                onChange={handleFileSelect}
                className="block w-full text-sm text-gray-500
                  file:mr-4 file:py-2 file:px-4
                  file:rounded-lg file:border-0
                  file:text-sm file:font-semibold
                  file:bg-primary-50 file:text-primary-700
                  hover:file:bg-primary-100
                  cursor-pointer"
              />
              {selectedFile && (
                <p className="mt-2 text-sm text-gray-600">
                  Selected: <span className="font-medium">{selectedFile.name}</span>
                </p>
              )}
            </div>

            <div className="bg-blue-50 border border-blue-200 rounded-lg p-3">
              <p className="text-sm text-blue-800">
                <strong>Format:</strong> File should have columns: First Name, Last Name, Title, Emails, Phones
              </p>
              <p className="text-xs text-blue-600 mt-1">
                Emails and phones should be in format: "email (label); email2 (label2)"
              </p>
            </div>

            <button
              onClick={handleImport}
              disabled={loading || !selectedFile}
              className="w-full mt-4 flex items-center justify-center gap-2 px-4 py-3 bg-primary-600 text-white rounded-lg hover:bg-primary-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              {loading ? (
                <>
                  <svg className="animate-spin h-5 w-5" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                  </svg>
                  Importing...
                </>
              ) : (
                <>
                  <FaFileUpload />
                  Import Contacts
                </>
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ImportExportModal;