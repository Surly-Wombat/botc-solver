import { useState } from 'react';

import Button from 'react-bootstrap/Button';
import Modal from 'react-bootstrap/Modal';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faTrashCan } from '@fortawesome/free-solid-svg-icons'

export default function InfoDisplay({ id, day, summary, onDelete }) {
    const [show, setShow] = useState(false);

    async function handleDelete() {
        try {
            const request = {
                method: 'DELETE',
                credentials: 'include',
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ id })
            }
            const response = await fetch('http://74.249.180.39:80/info', request);
            
            if(response.status == 204) {
                onDelete(id);
                setShow(false);
            }
            else console.error(`Error deleting data: ${response.error}`);
        } catch(err) {
            console.error(`Error deleting data: ${err}`);
        }
    }

    return (
        <>
            <tr>
                <td>{day}</td>
                <td>{summary}</td>
                <td><FontAwesomeIcon icon={faTrashCan} onClick={() => setShow(true)} /></td>
            </tr>

            <Modal show={show} onHide={() => setShow(false)} centered animation={false}>
                <Modal.Body>Are you sure you want to delete the info "{summary}"?</Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => setShow(false)}>
                        Cancel
                    </Button>
                    <Button variant="danger" onClick={handleDelete}>
                        Delete
                    </Button>
                </Modal.Footer>
            </Modal>
        </>
    )
}