import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

import RoleSelect from '../role-select';

import getRoleName from '../../helpers/role-name';

export default function OwnRole({ onChange }) {
    const [role, setRole] = useState("washerwoman");

    useEffect(() => {
        onChange({ role: "washerwoman", summary: "You are the Washerwoman" });
    }, []);

    function handleRoleChange(e) {
        setRole(e.target.value);
        onChange({ role: e.target.value, summary: `You are the ${getRoleName(e.target.value)}` });
    }

    return (
        <>
            <Form.Group>
                <Form.Label>Role</Form.Label>
                <RoleSelect value={role} onChange={handleRoleChange} />
            </Form.Group>
        </>
    )
}