import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

import PlayerSelect from '../../player-select';
import RoleSelect from '../../role-select';

import getRoleName from '../../../helpers/role-name';

export default function Washerwoman({ players, onChange }) {
    const [player1, setPlayer1] = useState("1");
    const [player2, setPlayer2] = useState("2");
    const [role, setRole] = useState("librarian");

    useEffect(() => {
        onChange({ info: { player1: "1", player2: "2", role: "librarian" }, summary: `${players[1]} or ${players[2]} is the Librarian` });
    }, []);

    function handlePlayer1Change(e) {
        setPlayer1(e.target.value);
        onChange({ info: { player1: e.target.value, player2, role }, summary: `${players[e.target.value]} or ${players[player2]} is the ${getRoleName(role)}` });
    }

    function handlePlayer2Change(e) {
        setPlayer2(e.target.value);
        onChange({ info: { player1, player2: e.target.value, role }, summary: `${players[player1]} or ${players[e.target.value]} is the ${getRoleName(role)}` });
    }

    function handleRoleChange(e) {
        setRole(e.target.value);
        onChange({ info: { player1, player2, role: e.target.value }, summary: `${players[player1]} or ${players[player2]} is the ${getRoleName(e.target.value)}` });
    }
    
    return (
        <>
        <Form.Group>
            <Form.Label>Player 1</Form.Label>
            <PlayerSelect players={players} value={player1} onChange={handlePlayer1Change} />
        </Form.Group>
        <Form.Group>
            <Form.Label>Player 2</Form.Label>
            <PlayerSelect players={players} value={player2} onChange={handlePlayer2Change} />
        </Form.Group>
        <Form.Group>
            <Form.Label>Role</Form.Label>
            <RoleSelect value={role} onChange={handleRoleChange} />
        </Form.Group>
        </>
    )
}