import React from 'react';
import { FaEnvelope, FaPhone, FaEdit, FaTrash, FaBriefcase } from 'react-icons/fa';

const ContactCard = ({ contact, onEdit, onDelete }) => {
  return (
    <div className="bg-white rounded-lg shadow-md hover:shadow-xl transition-shadow duration-300 overflow-hidden">
      <div className="bg-gradient-to-r from-primary-500 to-primary-600 p-4 text-white">
        <div className="flex justify-between items-start">
          <div>
            <h3 className="text-xl font-bold">
              {contact.firstName} {contact.lastName}
            </h3>
            {contact.title && (
              <p className="text-sm opacity-90 flex items-center gap-1 mt-1">
                <FaBriefcase className="text-xs" />
                {contact.title}
              </p>
            )}
          </div>
          <div className="w-12 h-12 bg-white rounded-full flex items-center justify-center text-primary-600 font-bold text-xl">
            {contact.firstName?.charAt(0)}
            {contact.lastName?.charAt(0)}
          </div>
        </div>
      </div>

      <div className="p-4 space-y-3">
        <div>
          <h4 className="text-xs font-semibold text-gray-500 uppercase mb-2">
            Email Addresses
          </h4>
          <div className="space-y-1">
            {contact.emails?.map((email, index) => (
              <div key={index} className="flex items-start gap-2 text-sm">
                <FaEnvelope className="text-primary-500 mt-1 flex-shrink-0" />
                <div>
                  <p className="text-gray-900">{email.email}</p>
                  <span className="text-xs text-gray-500 bg-gray-100 px-2 py-0.5 rounded">
                    {email.label}
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Phones */}
        <div>
          <h4 className="text-xs font-semibold text-gray-500 uppercase mb-2">
            Phone Numbers
          </h4>
          <div className="space-y-1">
            {contact.phones?.map((phone, index) => (
              <div key={index} className="flex items-start gap-2 text-sm">
                <FaPhone className="text-green-500 mt-1 flex-shrink-0" />
                <div>
                  <p className="text-gray-900">{phone.phoneNumber}</p>
                  <span className="text-xs text-gray-500 bg-gray-100 px-2 py-0.5 rounded">
                    {phone.label}
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className="border-t border-gray-200 px-4 py-3 bg-gray-50 flex gap-2">
        <button
          onClick={() => onEdit(contact)}
          className="flex-1 flex items-center justify-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors text-sm font-medium"
        >
          <FaEdit />
          Edit
        </button>
        <button
          onClick={() => onDelete(contact)}
          className="flex-1 flex items-center justify-center gap-2 px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-colors text-sm font-medium"
        >
          <FaTrash />
          Delete
        </button>
      </div>
    </div>
  );
};

export default ContactCard;