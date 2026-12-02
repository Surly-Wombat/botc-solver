import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

import PlayerSelect from '../../player-select';
import RoleSelect from '../../role-select';

import getRoleName from '../../../helpers/role-name';

export default function Undertaker({ players, onChange }) {
    const [player, setPlayer] = useState("1");
    const [role, setRole] = useState("washerwoman");

    useEffect(() => {
        onChange({ info: { player: "1", role: "washerwoman" }, summary: `${players[1]} was the Washerwoman` });
    }, []);

    function handlePlayerChange(e) {
        setPlayer(e.target.value);
        onChange({ info: { player: e.target.value, role }, summary: `${players[e.target.value]} was the ${getRoleName(role)}` });
    }

    function handleRoleChange(e) {
        setRole(e.target.value);
        onChange({ info: { player, role: e.target.value }, summary: `${players[player]} was the ${getRoleName(e.target.value)}` });
    }
    
    return (
        <>
        <Form.Group>
            <Form.Label>Player</Form.Label>
            <PlayerSelect players={players} value={player} onChange={handlePlayerChange} />
        </Form.Group>
        <Form.Group>
            <Form.Label>Role</Form.Label>
            <RoleSelect value={role} onChange={handleRoleChange} />
        </Form.Group>
        </>
    )
}